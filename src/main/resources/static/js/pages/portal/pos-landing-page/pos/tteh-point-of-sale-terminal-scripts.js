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

    /* =========== LOAD SAVED ORDER INTO POS CART ========== */
    window.loadOrderIntoPos = function (order) {

        if (!order || !Array.isArray(order.items)) {
            return false;
        }

        cart = order.items.map(item => {

            const product = products.find(
                product => Number(product.id) === Number(item.productId)
            );

            const variantName = item.variantName || "";

            const selectedVariant = product?.variants?.find(
                variant =>
                    String(variant.name || "").toLowerCase() ===
                    variantName.toLowerCase()
            );

            const price = Number(
                item.unitPrice ??
                item.price ??
                selectedVariant?.price ??
                product?.price ??
                0
            );

            return {
                key: `${item.productId}-${variantName}`,
                productId: Number(item.productId),

                name: item.name || product?.name || "Unknown Product",

                variant: variantName,

                price: price,

                quantity: Number(item.quantity) || 0,

                taxType: product
                    ? getProductTaxType(product, selectedVariant || null)
                    : normalizeTaxType(item.taxType),

                naacEligible: selectedVariant &&
                selectedVariant.naacEligible !== undefined
                    ? Boolean(selectedVariant.naacEligible)
                    : Boolean(product?.naacEligible),

                soloParentEligible: selectedVariant &&
                selectedVariant.soloParentEligible !== undefined
                    ? Boolean(selectedVariant.soloParentEligible)
                    : Boolean(product?.soloParentEligible)
            };
        });

        renderCart();

        return true;
    };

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

        const naacEligible = Boolean(
            variant && variant.naacEligible !== undefined
                ? variant.naacEligible
                : product.naacEligible
        );

        const soloParentEligible = Boolean(
            variant && variant.soloParentEligible !== undefined
                ? variant.soloParentEligible
                : product.soloParentEligible
        );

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
                naacEligible: naacEligible,
                soloParentEligible: soloParentEligible
            });

            console.log(cart);
        }

        renderCart();

        showToast(`${product.name}${variantName ? " · " + variantName : ""} added to cart`,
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

    /* =========== UPDATE CART BUTTONS ========== */
    const hasItems = cart.length > 0;

    $("#checkout, #saveOrder").prop("disabled", !hasItems);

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

        $("#discountItemList, #soloParentItemList, #statutoryItemList").html(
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

            toggleStatutoryDiscountFields();

        } else if (preset === "NAAC") {
            $("#naacDiscountFields").prop("hidden", false);
        } else if (preset === "Solo Parent") {
            $("#soloParentDiscountFields").prop("hidden", false);
        }

        renderDiscountItems();
    }

    /* =========== STATUTORY DISCOUNT CATEGORY FIELDS ========== */
    function toggleStatutoryDiscountFields() {

        const isBNPC = $("#statutoryDiscountCategory").val() === "BN_PC_5";

        $("#bnpcWeeklyPurchasesField").toggle(isBNPC);
        $("#bnpcFourKindsField").toggle(isBNPC);
    }

    $("#statutoryDiscountCategory").on("change", function () {
        toggleStatutoryDiscountFields();
    });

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
        $("#discountSuffix").text($(this).val() === "PERCENTAGE" ? "%" : "₱");
    });

    /* =========== INITIAL DISCOUNT FORM ========== */
    showDiscountFields("Store Discount");
    toggleStatutoryDiscountFields();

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

    /* =========== DISCOUNT CONFIGURATION ========== */
    const discountRates = {
        "Senior Citizen": 20,
        "PWD": 20,
        "NAAC": 20,
        "Solo Parent": 10
    };

    function getDiscountFormDetails() {
        let details = {
            preset: selectedDiscountPreset,
            appliesTo: "TOTAL_BILL",
            valueType: "PERCENTAGE",
            discountValue: 0,
            discountCategory: null,
            bnpcWeeklyPurchases: null,
            bnpcFourKindsVerified: false,
            customerName: "",
            customerIdNumber: "",
            customerAddress: "",
            customerTin: "",
            childName: null,
            childBirthDate: null,
            verifiedAnnualIncome: null
        };

        if (selectedDiscountPreset === "Store Discount") {
            details.appliesTo = $("#discountAppliesTo").val();

            details.valueType = $("#discountType").val() === "PERCENTAGE"
                ? "PERCENTAGE"
                : "FIXED_AMOUNT";

            details.discountValue = Number($("#discountValue").val());

        } else if (
            selectedDiscountPreset === "Senior Citizen" ||
            selectedDiscountPreset === "PWD"
        ) {
            details.appliesTo = $("#statutoryAppliesTo").val();
            details.discountCategory = $("#statutoryDiscountCategory").val();
            details.discountValue = details.discountCategory === "BN_PC_5" ? 5 : 20;
            details.bnpcWeeklyPurchases = Number($("#bnpcWeeklyPurchases").val() || 0);
            details.bnpcFourKindsVerified = $("#bnpcFourKindsVerified").is(":checked");

            details.customerName = $("#discountCustomerName").val().trim();
            details.customerIdNumber = $("#discountCustomerId").val().trim();
            details.customerAddress = $("#discountCustomerAddress").val().trim();
            details.customerTin = $("#discountCustomerTin").val().trim();
        } else if (selectedDiscountPreset === "NAAC") {
            details.appliesTo = $("#naacAppliesTo").val();
            details.discountValue = discountRates.NAAC;
            details.customerName = $("#naacCustomerName").val().trim();
            details.customerIdNumber = $("#naacCustomerId").val().trim();
            details.customerAddress = $("#naacCustomerAddress").val().trim();

        } else if (selectedDiscountPreset === "Solo Parent") {
            details.appliesTo = $("#soloParentAppliesTo").val();
            details.discountValue = discountRates["Solo Parent"];

            details.customerName = $("#soloParentName").val().trim();
            details.customerIdNumber = $("#soloParentId").val().trim();
            details.customerAddress = $("#soloParentAddress").val().trim();

            details.childName = $("#soloParentChildName").val().trim();
            details.childBirthDate = $("#soloParentBirthDate").val();

            details.verifiedAnnualIncome = $("#soloParentIncome").val()
                ? Number($("#soloParentIncome").val())
                : null;
        }

        return details;
    }

    /* =========== GET ELIGIBLE CART ITEMS ========== */
    function getApplicableDiscountItems(details) {
        return details.appliesTo === "PER_ITEM"
            ? cart.filter((item) => selectedDiscountItems.includes(item.key))
            : cart;
    }

    function isChildSixOrUnder(birthDate) {
        if (!birthDate) return false;

        const birth = new Date(birthDate + "T00:00:00");

        if (Number.isNaN(birth.getTime())) return false;

        const today = new Date();
        let age = today.getFullYear() - birth.getFullYear();
        const monthDifference = today.getMonth() - birth.getMonth();

        if (monthDifference < 0 || (monthDifference === 0 && today.getDate() < birth.getDate())) {
            age--;
        }

        return age >= 0 && age <= 6;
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

        const discount = appliedDiscountDetails;

        const request = {
            discountType: getDiscountType(discount.preset),
            valueType: discount.valueType,
            discountValue: discount.discountValue,
            discountAmount: roundMoney(paymentDiscount),
            appliesTo: discount.appliesTo,

            items: discount.items.map((item) => ({
                productId: Number(item.productId),
                discountAmount: roundMoney(item.discountAmount)
            }))
        };

        if (
            discount.preset === "Senior Citizen" ||
            discount.preset === "PWD"
        ) {
            request.discountCategory = discount.discountCategory;

            request.customerName = discount.customerName;
            request.customerIdNumber = discount.customerIdNumber;
            request.customerAddress = discount.customerAddress || null;
            request.customerTin = discount.customerTin || null;

            if (discount.discountCategory === "BN_PC_5") {
                request.bnpcWeeklyPurchases = discount.bnpcWeeklyPurchases;
                request.bnpcFourKindsVerified = discount.bnpcFourKindsVerified;
            }

        } else if (discount.preset === "NAAC") {

            request.customerName = discount.customerName;
            request.customerIdNumber = discount.customerIdNumber;
            request.customerAddress = discount.customerAddress || null;

        } else if (discount.preset === "Solo Parent") {

            request.customerName = discount.customerName;
            request.customerIdNumber = discount.customerIdNumber;
            request.customerAddress = discount.customerAddress || null;
            request.childName = discount.childName;
            request.childBirthDate = discount.childBirthDate;
            request.verifiedAnnualIncome = discount.verifiedAnnualIncome;
        }

        return [request];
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

            items: transaction.items.map((item) => {

                let taxType = normalizeTaxType(item.taxType);

                if (appliedDiscountDetails &&
                    appliedDiscountDetails.preset === "Solo Parent" &&
                    appliedDiscountDetails.items.some(
                        (discountItem) => discountItem.key === item.key
                    )) {
                    taxType = "VAT_EXEMPT";
                }

                const grossAmount = roundMoney(
                    Number(item.price) * Number(item.quantity)
                );

                const discountItem = appliedDiscountDetails &&
                appliedDiscountDetails.items
                    ? appliedDiscountDetails.items.find(
                        (discountItem) => discountItem.key === item.key
                    )
                    : null;

                const discountAmount = discountItem
                    ? roundMoney(discountItem.discountAmount)
                    : 0;

                const netAmount = roundMoney(grossAmount - discountAmount);

                return {
                    productId: Number(item.productId),
                    name: item.name,
                    variantName: item.variant || "",
                    quantity: Number(item.quantity),
                    unitPrice: roundMoney(item.price),
                    taxType: taxType,
                    grossAmount: grossAmount,
                    discountAmount: discountAmount,
                    netAmount: netAmount
                };
            }),

            discounts: buildDiscountRequest(),
            payments: buildPaymentRequest(transaction),

            subtotal: roundMoney(transaction.subtotal),
            discount: roundMoney(transaction.discount),
            withholdingTax: roundMoney(transaction.withholdingTax),

            vatBreakdown: transaction.vatBreakdown,

            total: roundMoney(transaction.total),
            cashReceived: roundMoney(transaction.cashReceived),
            change: roundMoney(transaction.change),
            status: transaction.status,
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

        const breakdown = {
            vatableGross: 0,
            vatableSales: 0,
            vatAmount: 0,
            vatExemptSales: 0,
            zeroRatedSales: 0,
            totalDiscount: roundMoney(discount)
        };

        if (!items.length) {
            return breakdown;
        }

        const discountPreset = appliedDiscountDetails
            ? appliedDiscountDetails.preset
            : null;

        items.forEach((item) => {

            const lineGross = roundMoney(
                Number(item.price) * Number(item.quantity)
            );

            const discountItem = appliedDiscountDetails &&
            appliedDiscountDetails.items
                ? appliedDiscountDetails.items.find(
                    (discountItem) => discountItem.key === item.key
                )
                : null;

            const lineDiscount = discountItem
                ? roundMoney(discountItem.discountAmount)
                : 0;

            let taxType = normalizeTaxType(item.taxType);

            if (discountPreset === "Solo Parent" && discountItem) {
                taxType = "VAT_EXEMPT";
            }

            /*
             * NAAC discount is calculated on VAT-exclusive sales.
             */
            const discountedGross = discountPreset === "NAAC"
                ? lineGross
                : roundMoney(Math.max(0, lineGross - lineDiscount));

            if (taxType === "VATABLE") {

                breakdown.vatableGross = roundMoney(
                    breakdown.vatableGross + discountedGross
                );

            } else if (taxType === "VAT_EXEMPT") {

                breakdown.vatExemptSales = roundMoney(
                    breakdown.vatExemptSales + discountedGross
                );

            } else if (taxType === "ZERO_RATED") {

                breakdown.zeroRatedSales = roundMoney(
                    breakdown.zeroRatedSales + discountedGross
                );
            }
        });

        breakdown.vatableSales = roundMoney(
            breakdown.vatableGross / 1.12
        );

        breakdown.vatAmount = roundMoney(
            breakdown.vatableGross - breakdown.vatableSales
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

        /* ZERO RATED */
        if (selectedDiscountPreset === "Zero Rated") {

            cart.forEach((item) => {
                item.appliedTaxType = "ZERO_RATED";
                item.appliedVatRate = 0;
            });

            paymentDiscount = 0;
            appliedDiscountDetails = null;

            $("#discountModal").removeClass("active");

            renderPaymentSummary();

            // showToast("Zero-Rated VAT treatment applied successfully.");

            return;
        }

        const details = getDiscountFormDetails();

        /* STORE DISCOUNT VALIDATION */
        if (details.preset === "Store Discount") {

            if (!Number.isFinite(details.discountValue) || details.discountValue <= 0) {
                showInfoPopup("Info", "Please enter a valid discount.");
                return;
            }

            if (details.valueType === "PERCENTAGE" && details.discountValue > 100) {
                showInfoPopup("Info", "Percentage discount cannot exceed 100%.");
                return;
            }
        }

        /* SENIOR CITIZEN / PWD VALIDATION */
        if (details.preset === "Senior Citizen" || details.preset === "PWD") {

            if (!details.customerName || !details.customerIdNumber) {
                showInfoPopup("Info", "Please enter the customer name and ID number.");
                return;
            }

            if (details.discountCategory === "BN_PC_5") {

                if (!Number.isFinite(details.bnpcWeeklyPurchases) ||
                    details.bnpcWeeklyPurchases < 0 || details.bnpcWeeklyPurchases > 2500) {
                    showInfoPopup("Info", "Weekly purchases must be between ₱0 and ₱2,500.");
                    return;
                }

            } else if (details.discountCategory !== "STATUTORY_DISCOUNT_20") {
                showInfoPopup("Info", "Please select a valid statutory discount category.");
                return;
            }
        }

        /* NAAC VALIDATION */
        if (details.preset === "NAAC") {

            if (!details.customerName || !details.customerIdNumber) {
                showInfoPopup("Info", "Please enter the NAAC customer name and PNSTM ID number.");
                return;
            }

            if (details.discountValue !== 20) {
                showInfoPopup("Info", 'Invalid NAAC discount rate.');
                return;
            }
        }

        /* SOLO PARENT VALIDATION */
        if (details.preset === "Solo Parent") {

            if (!details.customerName ||
                !details.customerIdNumber ||
                !details.childName ||
                !details.childBirthDate ||
                details.verifiedAnnualIncome === null) {
                showInfoPopup("Info", "Please complete the Solo Parent information.");
                return;
            }

            if (!isChildSixOrUnder(details.childBirthDate)) {
                showInfoPopup("Info", "The qualified child must be six years old or under.");
                return;
            }

            if (!Number.isFinite(details.verifiedAnnualIncome) ||
                details.verifiedAnnualIncome < 0 ||
                details.verifiedAnnualIncome >= 250000) {
                showInfoPopup("Info", "Solo Parent annual income must be below ₱250,000.");
                return;
            }
        }

        /* GET ELIGIBLE CART ITEMS */
        const applicableItems = getApplicableDiscountItems(details);

        if (!applicableItems.length) {

            console.log(details.preset);

            if (details.preset === "NAAC") {
                showInfoPopup("Info", "No eligible NAAC items found in the cart.");
            } else if (details.preset === "Solo Parent") {
                showInfoPopup("Info", "No eligible Solo Parent products found in the cart.");
            } else {
                showInfoPopup("Info", "Please select at least one item for the discount.");
            }

            return;
        }

        const applicableSubtotal = roundMoney(
            applicableItems.reduce(
                (sum, item) => sum + item.price * item.quantity,
                0
            )
        );

        if (applicableSubtotal <= 0) {
            showInfoPopup("Info", "Invalid discount amount.");
            return;
        }

        /* =========== BNPC WEEKLY ALLOWANCE ========== */
        let bnpcEligibleAmounts = {};

        if (
            (details.preset === "Senior Citizen" || details.preset === "PWD") &&
            details.discountCategory === "BN_PC_5"
        ) {
            const weeklyAllowance = 2500;
            const remainingAllowance = roundMoney(
                weeklyAllowance - details.bnpcWeeklyPurchases
            );

            if (remainingAllowance <= 0) {
                showInfoPopup("Info", "The ₱2,500 weekly BNPC allowance has already been used.");
                return;
            }

            let remainingAmount = remainingAllowance;

            applicableItems.forEach((item) => {
                const lineGross = roundMoney(item.price * item.quantity);
                const eligibleAmount = roundMoney(
                    Math.min(lineGross, remainingAmount)
                );

                bnpcEligibleAmounts[item.key] = eligibleAmount;

                remainingAmount = roundMoney(
                    remainingAmount - eligibleAmount
                );
            });

            const eligibleSubtotal = roundMoney(
                Object.values(bnpcEligibleAmounts).reduce(
                    (sum, amount) => sum + amount,
                    0
                )
            );

            if (eligibleSubtotal <= 0) {
                showInfoPopup("Info", "No remaining BNPC allowance is available.");
                return;
            }

            const usesFullAllowance = eligibleSubtotal >= remainingAllowance;

            if (usesFullAllowance && !details.bnpcFourKindsVerified) {
                showInfoPopup("Info", "Please verify the four kinds of eligible BNPC goods.");
                return;
            }

            paymentDiscount = roundMoney(eligibleSubtotal * 0.05);
        }

        /* =========== CALCULATE DISCOUNT ========== */
        else if (details.preset === "NAAC") {

            const vatExclusiveSubtotal = applicableItems.reduce(
                (sum, item) => {

                    const lineGross = item.price * item.quantity;

                    return sum + (
                        normalizeTaxType(item.taxType) === "VATABLE"
                            ? lineGross / 1.12
                            : lineGross
                    );
                },
                0
            );

            paymentDiscount = roundMoney(vatExclusiveSubtotal * 0.20);

        } else {

            paymentDiscount =
                details.valueType === "PERCENTAGE"
                    ? roundMoney(
                        applicableSubtotal * (details.discountValue / 100)
                    )
                    : Math.min(
                        roundMoney(details.discountValue),
                        applicableSubtotal
                    );
        }

        /* =========== ALLOCATE DISCOUNT PER ITEM ========== */
        let allocatedDiscount = 0;

        const isBnpcDiscount =
            (details.preset === "Senior Citizen" || details.preset === "PWD") &&
            details.discountCategory === "BN_PC_5";

        const totalAllocationBase = isBnpcDiscount
            ? Object.values(bnpcEligibleAmounts).reduce(
                (sum, amount) => sum + amount,
                0
            )
            : details.preset === "NAAC"
                ? applicableItems.reduce((sum, item) => {

                    const lineGross = item.price * item.quantity;

                    return sum + (
                        normalizeTaxType(item.taxType) === "VATABLE"
                            ? lineGross / 1.12
                            : lineGross
                    );
                }, 0)
                : applicableSubtotal;

        const discountItems = applicableItems.map((item, index) => {

            const lineGross = roundMoney(item.price * item.quantity);

            const allocationBase = isBnpcDiscount
                ? Number(bnpcEligibleAmounts[item.key] || 0)
                : details.preset === "NAAC"
                    ? (
                        normalizeTaxType(item.taxType) === "VATABLE"
                            ? lineGross / 1.12
                            : lineGross
                    )
                    : lineGross;

            let itemDiscount;

            if (index === applicableItems.length - 1) {

                itemDiscount = roundMoney(
                    paymentDiscount - allocatedDiscount
                );

            } else if (totalAllocationBase > 0) {

                itemDiscount = roundMoney(
                    paymentDiscount * (allocationBase / totalAllocationBase)
                );

                allocatedDiscount = roundMoney(
                    allocatedDiscount + itemDiscount
                );

            } else {
                itemDiscount = 0;
            }

            return {
                key: item.key,
                productId: Number(item.productId),
                discountAmount: itemDiscount
            };
        });

        appliedDiscountDetails = {
            ...details,
            items: discountItems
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

        /* VALIDATE CASH PAYMENT */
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
        const transaction = {
            branchCode: $("#branchCode").val(),
            customerId: $("#customerId").val()
                ? Number($("#customerId").val())
                : null,
            deviceDetails: getDeviceDetails(),
            transactionDate: new Date().toLocaleString("sv-SE", {timeZone: "Asia/Manila"}).replace(" ", "T"),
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
            status: 'COMPLETED'
        };

        /* =========== BUILD BACKEND TRANSACTION REQUEST ========== */
        const transactionRequest = buildTransactionRequest(transaction);

        console.log(
            "POS Transaction Request:",
            JSON.stringify(transactionRequest, null, 4),
        );

        submitTransaction(transactionRequest);

        console.log(transaction);



        /* DISPLAY RECEIPT */
        // displayReceipt(transactionRequest);
        // closePaymentModal();
        //
        // $("#receiptModal").addClass("active");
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
                            <td>${peso(item.unitPrice * item.quantity)}</td>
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

        if (!cart.length) {
            showToast("Please add items to the cart.");
            return;
        }

        $("#orderTableNumber").val("");

        $("#confirmSaveOrder").prop("disabled", true);

        $("#createOrderModal").addClass("show");

        setTimeout(function () {
            $("#orderTableNumber").trigger("focus");
        }, 200);

    });

    /* =========== VALIDATE TABLE NUMBER ========== */
    $("#orderTableNumber").on("input", function () {

        const tableNumber = $(this).val().trim();

        $("#confirmSaveOrder").prop(
            "disabled",
            !tableNumber || !cart.length
        );

    });

    /* =========== CONFIRM SAVE ORDER ========== */
    $("#confirmSaveOrder").on("click", function () {

        const tableNumber = $("#orderTableNumber").val().trim();

        if (!tableNumber) {
            showToast("Please enter the Table Name/Number.");
            return;
        }

        if (!cart.length) {
            showToast("Please add items to the cart.");
            return;
        }

        const orderRequest = {
            branchCode: $("#branchCode").val(),
            customerName: "Table " + tableNumber,
            tableNumber: tableNumber,

            items: cart.map(item => ({
                productId: Number(item.productId),
                variantName: item.variant || "",
                quantity: Number(item.quantity)
            }))

        };

        console.log(
            "Save Order Request:",
            JSON.stringify(orderRequest, null, 4)
        );

        submitOrder(orderRequest);

    });

    /* =========== CLOSE CREATE ORDER MODAL ========== */
    $("#closeCreateOrderModal").on("click", function () {

        $("#createOrderModal").removeClass("show");

    });


    /* =========== CLOSE CREATE ORDER ON BACKDROP ========== */
    $("#createOrderModal").on("click", function (event) {

        if (event.target === this) {
            $(this).removeClass("show");
        }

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

        if (nav !== "POS") {
            showToast(`${nav} screen · connect your page or modal.`);
        }
    });

    /* =========== INITIAL STATE ========== */
    $ordersView.prop('hidden', true);

    /* =========== VALIDATE TABLE NUMBER ========== */
    $("#orderTableNumber").on("input", function () {
        const tableNumber = $(this).val().trim();

        $("#confirmSaveOrder").prop(
            "disabled",
            !tableNumber || !cart.length
        );

    });


    /* =========== CONFIRM SAVE ORDER ========== */
    $("#confirmSaveOrder").on("click", function () {
        const tableNumber = $("#orderTableNumber").val().trim();

        if (!tableNumber) {
            showToast("Please enter the Table Name/Number.");
            return;
        }

        if (!cart.length) {
            showToast("Please add items to the cart.");
            return;
        }

        const orderRequest = {
            branchCode: $("#branchCode").val(),
            customerName: tableNumber,
            tableNumber: tableNumber,
            items: cart.map(item => ({
                productId: Number(item.productId),
                variantName: item.variant || "",
                quantity: Number(item.quantity)
            }))
        };

        console.log(orderRequest);

        // submitOrder(orderRequest);
    });


    /* =========== CLOSE CREATE ORDER MODAL ========== */
    $("#closeCreateOrderModal").on("click", function () {
        $("#createOrderModal").fadeOut(200);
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

    /* =========== SUBMIT TRANSACTION ========== */
    function submitTransaction(transaction) {

        const $confirmButton = $("#confirmPayment");

        $confirmButton.prop("disabled", true);

        $.ajax({
            url: "/api/v1/pos/create-transaction",
            type: "POST",
            contentType: "application/json",
            dataType: "json",
            data: JSON.stringify(transaction),

            success: function (response) {

                console.log(
                    "Transaction created:",
                    JSON.stringify(response, null, 4),
                );

                closePaymentModal();

                displayReceipt(response);

                $("#receiptModal").addClass("active");

                cart = [];
                paymentDiscount = 0;
                appliedDiscountDetails = null;
                withholdingTaxEnabled = false;
                selectedDiscountItems = [];

                renderCart();
            },

            error: function (xhr) {

                console.error("Transaction creation failed:", xhr);

                let message = "Unable to complete transaction.";

                if (xhr.responseJSON) {
                    message = xhr.responseJSON.message || message;
                }

                alert(message);
            },

            complete: function () {
                $confirmButton.prop("disabled", false);
            }
        });
    }

    /* =========== SUBMIT ORDER ========== */
    function submitOrder(orderRequest) {

        const $button = $("#confirmSaveOrder");

        $button.prop("disabled", true)
            .text("SAVING...");

        $.ajax({
            url: "/api/v1/pos/save-order",
            type: "POST",
            contentType: "application/json",
            dataType: "json",
            data: JSON.stringify(orderRequest),

            success: function (response) {
                console.log(
                    "Order saved:",
                    JSON.stringify(response, null, 4)
                );

                $("#createOrderModal").removeClass("show");

                cart = [];

                paymentDiscount = 0;
                appliedDiscountDetails = null;
                withholdingTaxEnabled = false;
                selectedDiscountItems = [];

                renderCart();

                showToast("Order saved successfully.");

                /*
                 * Refresh the Orders view if it is currently open.
                 */
                if ($("#ordersView").is(":visible")) {
                    loadOrders();
                }
            },

            error: function (xhr) {
                console.error(
                    "ORDER SAVING ERROR:",
                    xhr.responseJSON || xhr.responseText
                );

                const message =
                    xhr.responseJSON?.message ||
                    "Unable to save order.";

                showToast(message);
            },

            complete: function () {
                $button.prop("disabled", false)
                    .text("SAVE ORDER");
            }

        });

    }
});