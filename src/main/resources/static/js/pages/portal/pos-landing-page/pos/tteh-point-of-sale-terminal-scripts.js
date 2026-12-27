let categories = [];
let products = [];

$(document).ready(function () {

    /* =========== LOAD CATEGORIES AND PRODUCTS ========== */
    loadCategories().done(function (response) {
        categories = response;
        renderCategories();
    });

    loadProducts().done(function (response) {
        products = response;
        renderProducts();
    });

    function loadCategories() {
        return $.ajax({
            url: "/api/v1/pos/product-category",
            type: "GET",
            data: {
                branchCode: $("#branchCode").val(),
            },
            dataType: "json",
        });
    }

    function loadProducts() {
        return $.ajax({
            url: "/api/v1/pos/products",
            type: "GET",
            data: {
                branchCode: $("#branchCode").val(),
            },
            dataType: "json",
        });
    }

    /* =========== POS VARIABLES ========== */
    let selectedCategory = "All";
    let selectedVariantProduct = null;
    let cart = [];

    const peso = (value) => "₱" + Number(value || 0).toFixed(2);

    const roundMoney = (value) =>
        Math.round((Number(value || 0) + Number.EPSILON) * 100) / 100;

    const $categoryList = $("#categoryList");
    const $productsGrid = $("#productsGrid");
    const $searchInput = $("#productSearch");
    const $cartItems = $("#cartItems");
    const $variantModal = $("#variantModal");

    /* =========== VAT CLASSIFICATION ========== */
    function normalizeTaxType(value) {
        const type = String(value || "VATABLE")
            .trim()
            .toUpperCase()
            .replace(/[\s-]+/g, "_");

        if (["VAT_EXEMPT", "EXEMPT"].includes(type)) {
            return "VAT_EXEMPT";
        }

        if (["ZERO_RATED", "ZERO_RATE"].includes(type)) {
            return "ZERO_RATED";
        }

        return "VATABLE";
    }

    function getProductTaxType(product, variant = null) {
        const value =
            (variant &&
                (variant.taxType || variant.taxClassification || variant.vatType)) ||
            product.taxType ||
            product.taxClassification ||
            product.vatType ||
            "VATABLE";

        return normalizeTaxType(value);
    }

    /* =========== CATEGORY RENDERING ========== */
    function renderCategories() {
        $categoryList.html(
            categories
                .map(
                    (category) => `
                        <button class="category-btn ${selectedCategory === category.name ? "active" : ""}" data-category="${category.name}">
                            <i class="fa-solid ${category.icon}"></i>
                            <span>${category.name}</span>
                        </button>
                    `,
                ).join(""),
        );
    }

    /* =========== PRODUCT RENDERING ========== */
    function renderProducts() {
        const query = $searchInput.val().trim().toLowerCase();

        const filtered = products.filter(
            (product) =>
                (selectedCategory === "All" || product.category === selectedCategory) &&
                product.name.toLowerCase().includes(query),
        );

        $("#productCount").text(
            `${filtered.length} product${filtered.length === 1 ? "" : "s"}`,
        );

        $productsGrid.html(
            filtered.length
                ? filtered.map((product) => `
                    <article class="product-card" tabindex="0" data-product="${product.id}">
                        <div class="product-photo">
                            <img src="${product.image}"
                                 alt="${product.name}"
                                 loading="lazy"
                                 onerror="this.style.display='none';this.parentElement.innerHTML='<i class=&quot;fa-solid fa-mug-hot&quot; style=&quot;font-size:42px;color:#7a9b85&quot;></i>'">
                        </div>

                        <div class="product-info">
                            <div class="product-name" title="${product.name}">
                                ${product.name}
                            </div>
                            <div class="product-price">
                                ${
                    product.variants && product.variants.length > 0
                        ? `${peso(Math.min(...product.variants.map((variant) => Number(variant.price))))} - ${peso(Math.max(...product.variants.map((variant) => Number(variant.price))))}`
                        : peso(product.price)
                }
                            </div>
                            <div class="product-status">Available</div>
                        </div>
                    </article>
                `,).join("")
                : `
            <div style="grid-column:1/-1;text-align:center;padding:50px;color:#75827a">
                No products found.
            </div>
        `,
        );
    }

    /* =========== ADD TO CART ========== */
    function addToCart(product, variant = null) {
        const variantName = variant ? variant.name : "";
        const price = Number(variant ? variant.price : product.price);
        const taxType = getProductTaxType(product, variant);
        const key = `${product.id}-${variantName}`;
        const existing = cart.find((item) => item.key === key);

        if (existing) {
            existing.quantity++;
        } else {
            cart.push({
                key: key,
                productId: product.id,
                name: product.name,
                variant: variantName,
                price: price,
                quantity: 1,
                taxType: taxType,
            });

            console.log(cart);
        }

        renderCart();

        showToast(
            `${product.name}${variantName ? " · " + variantName : ""} added to cart`,
        );
    }

    /* =========== CART RENDERING ========== */
    function renderCart() {
        const count = cart.reduce((sum, item) => sum + item.quantity, 0);

        const subtotal = cart.reduce(
            (sum, item) => sum + item.price * item.quantity,
            0,
        );

        $("#cartCount").text(count);
        $("#subtotal").text(peso(subtotal));
        $("#checkout, #saveOrder").prop("disabled", count === 0);

        if (!cart.length) {
            $cartItems.html(`
                <div class="empty-cart">
                    <i class="fa-solid fa-cart-shopping"></i>
                    <strong>Your cart is empty</strong>
                    <span>Add products to get started.</span>
                </div>
            `);
            return;
        }

        $cartItems.html(cart.map(
            (item) => `
                        <div class="cart-item">
                            <div>
                                <div class="cart-item-name">${item.name}</div>
                                <div class="cart-item-meta">
                                    ${item.variant || "Regular"} · ${peso(item.price)} each
                                </div>
                                <div class="qty-controls">
                                    <button data-action="decrease" data-key="${item.key}" aria-label="Decrease quantity">−</button>
                                    <span>${item.quantity}</span>
                                    <button data-action="increase" data-key="${item.key}" aria-label="Increase quantity">+</button>
                                </div>
                            </div>

                            <div class="cart-item-price">
                                ${peso(item.price * item.quantity)}
                                <button class="icon-btn" data-action="remove" data-key="${item.key}" aria-label="Remove item">
                                    <i class="fa-solid fa-xmark"></i>
                                </button>
                            </div>

                        </div>
                    `,).join(""),
        );
    }

    /* =========== TOAST ========== */
    function showToast(message) {
        const $toast = $("#toast");
        $toast.text(message).addClass("show");

        clearTimeout(showToast.timer);

        showToast.timer = setTimeout(() => {
            $toast.removeClass("show");
        }, 2200);
    }

    /* =========== VARIANT MODAL ========== */
    function openVariantModal(product) {
        selectedVariantProduct = product;

        $("#variantTitle").text(product.name);

        $("#variantOptions").html(
            product.variants
                .map(
                    (variant, index) => `
                    <button class="variant-option" data-variant="${index}">
                        <span>${variant.name}</span>
                        <strong>${peso(variant.price)}</strong>
                    </button>
                `,).join(""),
        );

        $variantModal.addClass("show");
    }

    function closeVariantModal() {
        $variantModal.removeClass("show");
        selectedVariantProduct = null;
    }

    /* =========== CATEGORY SELECTION ========== */
    $categoryList.on("click", "[data-category]", function () {
        selectedCategory = $(this).attr("data-category");

        renderCategories();
        renderProducts();
    });

    /* =========== PRODUCT SELECTION ========== */
    $productsGrid.on("click", "[data-product]", function () {
        const productId = Number($(this).attr("data-product"));
        const product = products.find((item) => item.id === productId);

        if (!product) return;

        if (product.variants && product.variants.length) {
            openVariantModal(product);
        } else {
            addToCart(product);
        }
    });

    /* =========== KEYBOARD PRODUCT SELECTION ========== */
    $productsGrid.on("keydown", "[data-product]", function (event) {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();

            $(this).trigger("click");
        }
    });

    /* =========== VARIANT SELECTION ========== */
    $("#variantOptions").on("click", "[data-variant]", function () {
        if (!selectedVariantProduct) return;

        const variantIndex = Number($(this).attr("data-variant"));
        const variant = selectedVariantProduct.variants[variantIndex];

        if (!variant) return;

        addToCart(selectedVariantProduct, variant);
        closeVariantModal();
    });

    /* =========== PRODUCT SEARCH ========== */
    $searchInput.on("input", renderProducts);

    /* =========== CART QUANTITY AND REMOVE ========== */
    $cartItems.on("click", "[data-action]", function () {
        const action = $(this).attr("data-action");
        const key = $(this).attr("data-key");
        const item = cart.find((item) => item.key === key);

        if (!item) return;

        if (action === "increase") item.quantity++;

        if (action === "decrease") item.quantity--;

        if (action === "remove" || item.quantity <= 0) {
            cart = cart.filter((item) => item.key !== key);
        }

        renderCart();
    });

    /* =========== CLEAR CART ========== */
    $("#clearCart").on("click", function () {
        if (!cart.length) return;

        showConfirmPopup(
            "Clear Cart?",
            "Are you sure you want to remove all items from the cart?",
            function () {
                cart = [];
                paymentDiscount = 0;
                appliedDiscountDetails = null;
                selectedDiscountItems = [];

                renderCart();
            },
        );
    });


    /* =========== DISCOUNT VARIABLES ========== */
    let selectedDiscountPreset = "Store Discount";
    let selectedDiscountItems = [];
    let appliedDiscountDetails = null;

    function renderDiscountItems() {
        const itemHtml = cart
            .map((item) => {
                const selected = selectedDiscountItems.includes(item.key);

                return `
                <div class="discount-item-row">
                    <div class="discount-item-info">
                        <strong>${item.name} x ${item.quantity}</strong>
                        <span>
                            ${item.variant || "Regular"} · ${peso(item.price * item.quantity)}
                        </span>
                    </div>

                    <button type="button" class="discount-item-select ${selected ? "active" : ""}" data-discount-item="${item.key}">
                        ${selected ? "Selected" : "Select"}
                    </button>
                </div>
            `;
            }).join("");

        $("#discountItemList, #soloParentItemList").html(
            itemHtml || '<p class="muted-row">No cart items available.</p>',
        );
    }

    function showDiscountFields(preset) {
        $(".discount-form-section").prop("hidden", true);

        if (preset === "Store Discount") {
            $("#storeDiscountFields").prop("hidden", false);
        } else if (preset === "Senior Citizen" || preset === "PWD") {
            $("#statutoryDiscountFields").prop("hidden", false);

            $("#discountCustomerId").attr(
                "placeholder",
                preset === "PWD" ? "PWD ID" : "Senior Citizen ID",
            );
        } else if (preset === "NAAC") {
            $("#naacDiscountFields").prop("hidden", false);
        } else if (preset === "Solo Parent") {
            $("#soloParentDiscountFields").prop("hidden", false);
        }

        renderDiscountItems();
    }

    $(document).on("click", ".discount-preset", function () {
        selectedDiscountPreset = $(this).data("discount");

        $(".discount-preset").removeClass("active");
        $(this).addClass("active");

        showDiscountFields(selectedDiscountPreset);
    });


    /* =========== SELECT CART ITEMS FOR DISCOUNT ========== */
    $(document).on("click", "[data-discount-item]", function () {
        const key = $(this).attr("data-discount-item");

        if (selectedDiscountItems.includes(key)) {
            selectedDiscountItems = selectedDiscountItems.filter(
                (item) => item !== key,
            );
        } else {
            selectedDiscountItems.push(key);
        }

        renderDiscountItems();
    });

    /* =========== UPDATE DISCOUNT SUFFIX ========== */
    $("#discountType").on("change", function () {
        $("#discountSuffix").text($(this).val() === "percentage" ? "%" : "₱");
    });

    /* =========== INITIAL DISCOUNT FORM ========== */
    showDiscountFields("Store Discount");

    /* =========== PAYMENT VARIABLES ========== */
    let selectedPaymentMethod = "Cash";
    let paymentDiscount = 0;
    let withholdingTaxEnabled = false;

    function getCartSubtotal() {
        return cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
    }

    /* =========== POS TRANSACTION REQUEST ========== */
    function getDiscountType(preset) {
        const discountTypes = {
            "Store Discount": "STORE_DISCOUNT",
            "Senior Citizen": "SENIOR_CITIZEN",
            "PWD": "PWD",
            "NAAC": "NAAC",
            "Solo Parent": "SOLO_PARENT",
            "Zero Rated": "ZERO_RATED"
        };

        return discountTypes[preset] || "STORE_DISCOUNT";
    }

    function getPaymentMethod() {
        const method = String(selectedPaymentMethod || "Cash")
            .trim()
            .toUpperCase()
            .replace(/[\s-]+/g, "_");

        if (method === "EWALLET") {
            return "E_WALLET";
        }

        if (method === "BANK") {
            return "BANK_TRANSFER";
        }

        return method;
    }

    function getPaymentProvider(paymentMethod) {
        if (paymentMethod === "CASH") {
            return "CASH";
        }

        if (paymentMethod === "E_WALLET") {
            return $("#paymentProvider").val() || "GCASH";
        }

        if (paymentMethod === "BANK_TRANSFER") {
            return $("#paymentProvider").val() || "BANK_TRANSFER";
        }

        return paymentMethod;
    }

    function buildDiscountRequest() {
        if (!appliedDiscountDetails || paymentDiscount <= 0) {
            return [];
        }

        return [{
            discountType: getDiscountType(selectedDiscountPreset),
            valueType: appliedDiscountDetails.valueType,
            discountValue: appliedDiscountDetails.discountValue,
            discountAmount: roundMoney(paymentDiscount),
            customerName: appliedDiscountDetails.customerName,
            customerIdNumber: appliedDiscountDetails.customerIdNumber,

            items: appliedDiscountDetails.items.map((item) => ({
                productId: Number(item.productId),
                discountAmount: roundMoney(item.discountAmount)
            }))
        }];
    }

    function buildPaymentRequest(transaction) {
        const paymentMethod = getPaymentMethod();

        const payment = {
            paymentMethod: paymentMethod,
            paymentProvider: getPaymentProvider(paymentMethod),
            amount: roundMoney(transaction.total)
        };

        if (paymentMethod === "CASH") {
            payment.cashReceived = roundMoney(transaction.cashReceived);
            payment.changeAmount = roundMoney(transaction.change);
        } else {
            const referenceNumber = $("#paymentReference").val();

            if (referenceNumber) {
                payment.paymentReference = {
                    referenceNumber: referenceNumber.trim()
                };
            }
        }

        return [payment];
    }

    function buildTransactionRequest(transaction) {

        return {
            branchCode: transaction.branchCode,
            customerId: transaction.customerId,
            transactionDate: transaction.transactionDate,
            paymentMethod: transaction.paymentMethod,
            deviceDetails: transaction.deviceDetails,

            items: transaction.items.map((item, index) => ({
                productId: Number(item.productId),
                name: item.name,
                variantName: item.variant || "",
                quantity: Number(item.quantity),
                unitPrice: roundMoney(item.price),
                taxType: normalizeTaxType(item.taxType)
            })),

            discounts: buildDiscountRequest(transaction),
            payments: buildPaymentRequest(transaction),

            subtotal: roundMoney(transaction.subtotal),
            discount: roundMoney(transaction.discount),
            withholdingTax: roundMoney(transaction.withholdingTax),

            vatBreakdown: transaction.vatBreakdown,

            total: roundMoney(transaction.total),
            cashReceived: roundMoney(transaction.cashReceived),
            change: roundMoney(transaction.change)
        };
    }

    /* GET DEVICE NAME */
    function getDeviceDetails() {

        const ua = navigator.userAgent;

        let operatingSystem = "UNKNOWN";
        let browser = "UNKNOWN";
        let deviceType = "UNKNOWN";

        if (/Windows/i.test(ua)) operatingSystem = "WINDOWS";
        else if (/Android/i.test(ua)) operatingSystem = "ANDROID";
        else if (/iPhone|iPad|iPod/i.test(ua)) operatingSystem = "IOS";
        else if (/Macintosh/i.test(ua)) operatingSystem = "MAC";
        else if (/Linux/i.test(ua)) operatingSystem = "LINUX";

        if (/Edg/i.test(ua)) browser = "EDGE";
        else if (/Chrome/i.test(ua)) browser = "CHROME";
        else if (/Firefox/i.test(ua)) browser = "FIREFOX";
        else if (/Safari/i.test(ua)) browser = "SAFARI";

        deviceType = /Android|iPhone|iPad|iPod/i.test(ua)
            ? "MOBILE"
            : "DESKTOP";

        const browserVersionMatch = ua.match(
            /(?:Edg|Chrome|Firefox|Version)\/([\d.]+)/
        );

        return {
            deviceName: `${operatingSystem}-${browser}`,
            deviceType: deviceType,
            operatingSystem: operatingSystem,
            browser: browser,
            browserVersion: browserVersionMatch
                ? browserVersionMatch[1]
                : "UNKNOWN",
            platform: navigator.platform,
            userAgent: ua,
            screenResolution: `${screen.width}x${screen.height}`,
            language: navigator.language,
            timeZone: Intl.DateTimeFormat().resolvedOptions().timeZone
        };
    }

    /* =========== CASH PAYMENT DETAILS ========== */
    function updateCashPaymentDetails(amountDue) {
        const isCash = selectedPaymentMethod === "CASH";

        $("#cashPaymentDetails").toggle(isCash);

        if (!isCash) {
            $("#paymentChange").text(peso(0));
            return;
        }

        const cashReceived = roundMoney(Number($("#cashReceived").val()) || 0);
        const change = Math.max(0, roundMoney(cashReceived - amountDue));

        $("#paymentChange").text(peso(change));
    }

    function getCashPaymentDetails(amountDue) {
        if (selectedPaymentMethod !== "CASH") {
            return {
                cashReceived: 0,
                change: 0,
            };
        }

        const cashReceived = roundMoney(Number($("#cashReceived").val()) || 0);

        return {
            cashReceived: cashReceived,
            change: Math.max(0, roundMoney(cashReceived - amountDue)),
        };
    }

    /* =========== BIR VAT BREAKDOWN CALCULATION ========== */
    function calculateVatBreakdown(items, discount) {
        const subtotal = roundMoney(
            items.reduce(
                (sum, item) => sum + Number(item.price) * Number(item.quantity),
                0,
            ),
        );

        const totalDiscount = Math.min(roundMoney(discount), subtotal);

        const breakdown = {
            vatableGross: 0,
            vatableSales: 0,
            vatAmount: 0,
            vatExemptSales: 0,
            zeroRatedSales: 0,
            totalDiscount: totalDiscount,
        };

        if (subtotal <= 0) {
            return breakdown;
        }

        let allocatedDiscount = 0;

        items.forEach((item, index) => {
            const lineGross = roundMoney(Number(item.price) * Number(item.quantity));

            let lineDiscount;

            if (index === items.length - 1) {
                lineDiscount = roundMoney(totalDiscount - allocatedDiscount);
            } else {
                lineDiscount = roundMoney(totalDiscount * (lineGross / subtotal));
                allocatedDiscount = roundMoney(allocatedDiscount + lineDiscount);
            }

            lineDiscount = Math.max(0, Math.min(lineDiscount, lineGross));
            const discountedGross = roundMoney(lineGross - lineDiscount);

            const taxType = normalizeTaxType(item.taxType);

            if (taxType === "VATABLE") {
                breakdown.vatableGross = roundMoney(
                    breakdown.vatableGross + discountedGross,
                );
            } else if (taxType === "VAT_EXEMPT") {
                breakdown.vatExemptSales = roundMoney(
                    breakdown.vatExemptSales + discountedGross,
                );
            } else if (taxType === "ZERO_RATED") {
                breakdown.zeroRatedSales = roundMoney(
                    breakdown.zeroRatedSales + discountedGross,
                );
            }
        });

        breakdown.vatableSales = roundMoney(breakdown.vatableGross / 1.12);
        breakdown.vatAmount = roundMoney(
            breakdown.vatableGross - breakdown.vatableSales,
        );

        return breakdown;
    }


    /* =========== PAYMENT SUMMARY ========== */
    function renderPaymentSummary() {
        const subtotal = roundMoney(getCartSubtotal());
        const discount = Math.min(roundMoney(paymentDiscount), subtotal);
        const discountedSubtotal = roundMoney(subtotal - discount);
        const withholdingTax = withholdingTaxEnabled
            ? roundMoney(discountedSubtotal * 0.02)
            : 0;

        const amountDue = Math.max(
            0,
            roundMoney(discountedSubtotal - withholdingTax),
        );

        const vatBreakdown = calculateVatBreakdown(cart, discount);

        $("#paymentSubtotal").text(peso(subtotal));
        $("#paymentDiscount").text("-" + peso(discount));
        $("#paymentWithholdingTax").text(peso(withholdingTax));
        $("#paymentAmountDue").text(peso(amountDue));

        /* Update Cash Received and Change */
        updateCashPaymentDetails(amountDue);

        return {
            subtotal: subtotal,
            discount: discount,
            withholdingTax: withholdingTax,
            amountDue: amountDue,
            vatBreakdown: vatBreakdown,
        };
    }


    /* =========== OPEN PAYMENT MODAL ========== */
    function openPaymentModal() {
        if (!cart.length) return;

        selectedPaymentMethod = "CASH";
        paymentDiscount = 0;
        appliedDiscountDetails = null;
        withholdingTaxEnabled = false;
        selectedDiscountItems = [];

        $(".payment-method").removeClass("active");
        $('.payment-method[data-method="CASH"]').addClass("active");

        $("#withholdingTax").prop("checked", false);

        /* Reset cash payment details */
        $("#cashReceived").val("");
        $("#paymentChange").text(peso(0));
        $("#paymentModal").addClass("active");

        renderPaymentSummary();
    }

    function closePaymentModal() {
        $("#paymentModal").removeClass("active");
    }

    $("#checkout").on("click", function () {
        openPaymentModal();
    });

    /* =========== CLOSE PAYMENT MODAL ========== */
    $("#closePaymentModal").on("click", closePaymentModal);

    $("#paymentModal").on("click", function (event) {
        if (event.target === this) {
            closePaymentModal();
        }
    });

    /* =========== PAYMENT METHOD SELECTION ========== */
    $(document).on("click", ".payment-method", function () {
        selectedPaymentMethod = $(this).attr("data-method");

        $(".payment-method").removeClass("active");
        $(this).addClass("active");

        renderPaymentSummary();
    });

    /* =========== CASH RECEIVED INPUT ========== */
    $("#cashReceived").on("input", function () {
        const payment = renderPaymentSummary();

        updateCashPaymentDetails(payment.amountDue);
    });

    /* =========== WITHHOLDING TAX ========== */
    $("#withholdingTax").on("change", function () {
        withholdingTaxEnabled = $(this).is(":checked");

        renderPaymentSummary();
    });

    /* =========== DISCOUNT MODAL ========== */
    $("#openDiscountModal").on("click", function () {
        $("#discountModal").addClass("active");
    });

    $("#closeDiscountModal").on("click", function () {
        $("#discountModal").removeClass("active");
    });

    /* =========== APPLY DISCOUNT ========== */
    $("#applyDiscount").on("click", function () {
        const discountType = $("#discountType").val();
        const discountValue = Number($("#discountValue").val());

        if (!Number.isFinite(discountValue) || discountValue <= 0) {
            showToast("Please enter a valid discount.");
            return;
        }

        if (discountType === "percentage" && discountValue > 100) {
            showToast("Percentage discount cannot exceed 100%.");
            return;
        }

        const applicableItems = selectedDiscountItems.length
            ? cart.filter((item) => selectedDiscountItems.includes(item.key))
            : cart;

        if (!applicableItems.length) {
            showToast("Please select at least one item for the discount.");
            return;
        }

        const applicableSubtotal = roundMoney(
            applicableItems.reduce(
                (sum, item) => sum + item.price * item.quantity,
                0,
            ),
        );

        paymentDiscount =
            discountType === "percentage"
                ? roundMoney(applicableSubtotal * (discountValue / 100))
                : Math.min(roundMoney(discountValue), applicableSubtotal);

        let allocatedDiscount = 0;

        const discountItems = applicableItems.map((item, index) => {
            const lineGross = roundMoney(item.price * item.quantity);

            let itemDiscount;

            if (index === applicableItems.length - 1) {
                itemDiscount = roundMoney(
                    paymentDiscount - allocatedDiscount,
                );
            } else {
                itemDiscount = roundMoney(
                    paymentDiscount * (lineGross / applicableSubtotal),
                );

                allocatedDiscount = roundMoney(
                    allocatedDiscount + itemDiscount,
                );
            }

            itemDiscount = Math.min(itemDiscount, lineGross);

            return {
                productId: Number(item.productId),
                discountAmount: itemDiscount,
            };
        });

        appliedDiscountDetails = {
            valueType: discountType === "percentage"
                ? "PERCENTAGE"
                : "FIXED_AMOUNT",
            discountValue: discountValue,
            customerName: $("#discountCustomerName").val() || "",
            customerIdNumber: $("#discountCustomerId").val() || "",
            items: discountItems,
        };

        $("#discountModal").removeClass("active");
        renderPaymentSummary();

        showToast("Discount applied successfully.");
    });

    /* =========== REMOVE DISCOUNT ========== */
    $("#removeDiscount").on("click", function () {
        paymentDiscount = 0;
        appliedDiscountDetails = null;
        selectedDiscountItems = [];

        $("#discountValue").val("");

        renderPaymentSummary();
        showToast("Discount removed.");
    });

    /* =========== CONFIRM PAYMENT ========== */
    $("#confirmPayment").on("click", function () {
        if (!cart.length) return;

        const payment = renderPaymentSummary();

        if (!Number.isFinite(payment.amountDue) || payment.amountDue < 0) {
            showToast("Invalid payment amount.");
            return;
        }

        const cashPayment = getCashPaymentDetails(payment.amountDue);

        /* Validate cash payment */
        if (selectedPaymentMethod === "CASH") {
            if (cashPayment.cashReceived <= 0) {
                showToast("Please enter the cash received.");

                $("#cashReceived").trigger("focus");
                return;
            }

            if (cashPayment.cashReceived < payment.amountDue) {
                showToast("Insufficient cash received.");

                $("#cashReceived").trigger("focus");
                return;
            }
        }

        /* =========== ORIGINAL POS TRANSACTION ========== */

        /* =========== SAMPLE TRANSACTION RESPONSE FOR RECEIPT ========== */
        const transaction = {
            invoiceNumber: "INV-" + Date.now(),
            branchCode: $("#branchCode").val(),
            customerId: $("#customerId").val()
                ? Number($("#customerId").val())
                : null,
            deviceDetails: getDeviceDetails(),
            transactionDate: new Date().toLocaleString("sv-SE", {
                timeZone: "Asia/Manila"}).replace(" ", "T"),
            paymentMethod: selectedPaymentMethod,

            items: cart.map((item) => ({
                key: item.key,
                productId: item.productId,
                name: item.name,
                variant: item.variant,
                price: item.price,
                quantity: item.quantity,
                taxType: item.taxType,
            })),

            subtotal: payment.subtotal,
            discount: payment.discount,
            withholdingTax: payment.withholdingTax,
            vat: payment.vatBreakdown.vatAmount,
            vatBreakdown: payment.vatBreakdown,
            total: payment.amountDue,
            cashReceived: cashPayment.cashReceived,
            change: cashPayment.change,
        };

        /* =========== BUILD BACKEND TRANSACTION REQUEST ========== */
        const transactionRequest = buildTransactionRequest(transaction);

        console.log(
            "POS Transaction Request:",
            JSON.stringify(transactionRequest, null, 4),
        );

        submitTransaction(transactionRequest);

        // console.log(
        //     "Transaction Response for Receipt:",
        //     JSON.stringify(transaction, null, 4),
        // );

        /* DISPLAY RECEIPT */
        // displayReceipt(transaction);
        // closePaymentModal();

        $("#receiptModal").addClass("active");
    });

    /* =========== DISPLAY RECEIPT ========== */
    function displayReceipt(transaction) {
        const date = transaction.transactionDate instanceof Date
            ? transaction.transactionDate
            : new Date(transaction.transactionDate);

        const vat = transaction.vatBreakdown ||
            calculateVatBreakdown(transaction.items, transaction.discount);

        /* RECEIPT DETAILS */
        $("#invoiceNumber").text(transaction.invoiceNumber);
        $("#invoiceDate").text(
            date
                .toLocaleString("en-US", {
                    month: "2-digit",
                    day: "2-digit",
                    year: "numeric",
                    hour: "2-digit",
                    minute: "2-digit",
                    hour12: false,
                })
                .replace(",", ""),
        );

        $("#receiptCashier").text("Cashier");
        $("#receiptBranch").text($("#branchCode").val());
        $("#receiptPaymentMethod").text(transaction.paymentMethod);

        /* RECEIPT ITEMS */
        $("#receiptItems").html(
            transaction.items
                .map(
                    (item) => `
                        <tr>
                            <td>
                                ${item.name}
                                ${item.variantName ? `<br><small>${item.variantName}</small>` : ""}
                            </td>
                            <td>${item.quantity}</td>
                            <td>${peso(item.price * item.quantity)}</td>
                        </tr>
                    `,
                ).join(""),
        );

        /* ITEM COUNT */
        $("#receiptItemCount").text(transaction.items.length);

        /* TOTAL QUANTITY */
        $("#receiptQuantityCount").text(
            transaction.items.reduce(
                (total, item) => total + Number(item.quantity || 0),
                0,
            ),
        );

        /* =========== BIR VAT BREAKDOWN ========== */
        $("#receiptVatableSales").text(peso(vat.vatableSales));
        $("#receiptVatAmount").text(peso(vat.vatAmount));
        $("#receiptVatExemptSales").text(peso(vat.vatExemptSales));
        $("#receiptZeroRatedSales").text(peso(vat.zeroRatedSales));
        $("#receiptVat").text(peso(vat.vatAmount));

        /* =========== RECEIPT TOTALS ========== */
        $("#receiptSubtotal").text(peso(transaction.subtotal));
        $("#receiptDiscount").text("-" + peso(transaction.discount));
        $("#receiptWithholding").text(peso(transaction.withholdingTax));
        $("#receiptTotal").text(peso(transaction.total));
        $("#receiptCashReceived").text(peso(transaction.cashReceived));
        $("#receiptChange").text(peso(transaction.change));
    }


    /* =========== PRINT RECEIPT ========== */
    $("#printReceipt").on("click", function () {
        console.log("Printing...");
        console.log("Cart: " + cart);
        window.print();
    });

    /* =========== CLOSE RECEIPT ========== */
    $("#closeReceipt").on("click", function () {
        $("#receiptModal").removeClass("active");

        cart = [];
        paymentDiscount = 0;
        appliedDiscountDetails = null;
        withholdingTaxEnabled = false;
        selectedDiscountItems = [];

        renderCart();
        renderPaymentSummary();
        showToast("Transaction completed.");
    });

    /* =========== SAVE ORDER ========== */
    $("#saveOrder").on("click", function () {
        if (!cart.length) return;

        showToast("Demo: connect this button to your order API.");
    });

    /* =========== CLOSE VARIANT MODAL ========== */
    $("#closeVariant").on("click", closeVariantModal);
    $variantModal.on("click", function (event) {
        if (event.target === this) {
            closeVariantModal();
        }
    });

    /* =========== BOTTOM NAVIGATION ========== */
    $(".bottom-nav").on("click", "[data-nav]", function () {
        const nav = $(this).attr("data-nav");

        $(".nav-btn").removeClass("active");
        $(this).addClass("active");

        if (nav !== "Customer") {
            showToast(`${nav} screen · connect your page or modal.`);
        }
    });

    /* =========== INITIALIZE POS ========== */
    renderCategories();
    renderProducts();
    renderCart();


    /* =========== EXIT POS ========== */
    let posExitUrl = "/app/portal/pos-dashboard";

    $(document).on("click", "#exitPos", function (e) {
        e.preventDefault();
        $("#posExitModal").addClass("show");
    });

    $(document).on("click", ".pos-exit-cancel", function () {
        $("#posExitModal").removeClass("show");
    });

    $(document).on("click", ".pos-exit-confirm", function () {
        window.location.href = posExitUrl;
    });

    $(document).on("click", "#posExitModal", function (e) {
        if ($(e.target).is("#posExitModal")) {
            $(this).removeClass("show");
        }
    });

    function submitTransaction(transaction) {

        const $confirmButton = $("#confirmPaymentBtn");

        $confirmButton.prop("disabled", true);

        $.ajax({
            url: "/api/v1/pos/create-transaction",
            type: "POST",
            contentType: "application/json",
            dataType: "json",
            data: JSON.stringify(transaction),

            success: function(response) {
                console.log("Transaction created:", response);

                // Use the backend response for the receipt
                const transactionResponse = response.data || response;

                displayReceipt(transactionResponse);

                closePaymentModal();

                $("#receiptModal").addClass("active");

                // Clear cart only after successful transaction
                cart = [];

                renderCart();
            },

            error: function(xhr) {

                console.error("Transaction creation failed:", xhr);

                let message = "Unable to complete transaction.";

                if (xhr.responseJSON) {
                    message = xhr.responseJSON.message || message;
                }

                alert(message);
            },

            complete: function() {
                $confirmButton.prop("disabled", false);
            }
        });
    }
});