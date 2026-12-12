
$(document).ready(function() {
    const categories = [
        { name: "All", icon: "fa-mug-hot" },
        { name: "Coffee", icon: "fa-mug-saucer" },
        { name: "Appetizers", icon: "fa-bowl-food" },
        { name: "Bars", icon: "fa-burger" },
        { name: "Cheesecake", icon: "fa-cake-candles" },
        { name: "Cookies", icon: "fa-cookie-bite" }
    ];

    const products = [
        { id: 1, name: "Americano", category: "Coffee", price: 90, variants: [{ name: "Hot", price: 90 }, { name: "Iced", price: 95 }], image: "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600" },
        { id: 2, name: "Authentic Caesar Salad", category: "Appetizers", price: 135, image: "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=600" },
        { id: 3, name: "Baby Back Ribs", category: "Appetizers", price: 199, image: "https://images.unsplash.com/photo-1544025162-d76694265947?w=600" },
        { id: 4, name: "Biscoff Cookie", category: "Cookies", price: 99, image: "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?w=600" },
        { id: 5, name: "Biscoff Milk Cloud", category: "Coffee", price: 190, variants: [{ name: "Hot", price: 190 }, { name: "Iced", price: 195 }], image: "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=600" },
        { id: 6, name: "Blueberry Cheesecake", category: "Cheesecake", price: 239, image: "https://images.unsplash.com/photo-1533134242443-d4fd215305ad?w=600" },
        { id: 7, name: "Brownies", category: "Bars", price: 39, image: "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=600" },
        { id: 8, name: "Buldak & Ranch Fries", category: "Appetizers", price: 99, image: "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=600" },
        { id: 9, name: "Caesar Salad", category: "Appetizers", price: 249, image: "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600" },
        { id: 10, name: "Cafe Latte", category: "Coffee", price: 120, variants: [{ name: "Hot", price: 120 }, { name: "Iced", price: 125 }], image: "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=600" },
        { id: 11, name: "Cappuccino", category: "Coffee", price: 120, variants: [{ name: "Hot", price: 120 }, { name: "Iced", price: 125 }], image: "https://images.unsplash.com/photo-1534778101976-62847782c213?w=600" },
        { id: 12, name: "Caramel Bar", category: "Bars", price: 39, image: "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=600" }
    ];

    let selectedCategory = "All";
    let selectedVariantProduct = null;
    let cart = [];

    const peso = value => "₱" + Number(value).toFixed(2);
    const $categoryList = $("#categoryList");
    const $productsGrid = $("#productsGrid");
    const $searchInput = $("#productSearch");
    const $cartItems = $("#cartItems");
    const $variantModal = $("#variantModal");

    function renderCategories() {
        $categoryList.html(categories.map(category => `
            <button class="category-btn ${selectedCategory === category.name ? "active" : ""}" data-category="${category.name}">
                <i class="fa-solid ${category.icon}"></i>
                <span>${category.name}</span>
            </button>
        `).join(""));
    }

    function renderProducts() {
        const query = $searchInput.val().trim().toLowerCase();
        const filtered = products.filter(product =>
            (selectedCategory === "All" || product.category === selectedCategory) &&
            product.name.toLowerCase().includes(query)
        );

        $("#productCount").text(`${filtered.length} product${filtered.length === 1 ? "" : "s"}`);

        $productsGrid.html(filtered.length ? filtered.map(product => `
            <article class="product-card" tabindex="0" data-product="${product.id}">
                <div class="product-photo">
                    <img src="${product.image}" alt="${product.name}" loading="lazy"
                        onerror="this.style.display='none';this.parentElement.innerHTML='<i class=&quot;fa-solid fa-mug-hot&quot; style=&quot;font-size:42px;color:#7a9b85&quot;></i>'">
                </div>
                <div class="product-info">
                    <div class="product-name" title="${product.name}">${product.name}</div>
                    <div class="product-price">
                        ${product.variants
            ? `${peso(Math.min(...product.variants.map(variant => variant.price)))} - ${peso(Math.max(...product.variants.map(variant => variant.price)))}`
            : peso(product.price)}
                    </div>
                    <div class="product-status">Available</div>
                </div>
            </article>
        `).join("") : `
            <div style="grid-column:1/-1;text-align:center;padding:50px;color:#75827a">
                No products found.
            </div>
        `);
    }

    function addToCart(product, variant = null) {
        const variantName = variant ? variant.name : "";
        const price = variant ? variant.price : product.price;
        const key = `${product.id}-${variantName}`;
        const existing = cart.find(item => item.key === key);

        if (existing) {
            existing.quantity++;
        } else {
            cart.push({
                key: key,
                productId: product.id,
                name: product.name,
                variant: variantName,
                price: price,
                quantity: 1
            });
        }

        renderCart();
        showToast(`${product.name}${variantName ? " · " + variantName : ""} added to cart`);
    }

    function renderCart() {
        const count = cart.reduce((sum, item) => sum + item.quantity, 0);
        const subtotal = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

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

        $cartItems.html(cart.map(item => `
            <div class="cart-item">
                <div>
                    <div class="cart-item-name">${item.name}</div>
                    <div class="cart-item-meta">${item.variant || "Regular"} · ${peso(item.price)} each</div>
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
        `).join(""));
    }

    function showToast(message) {
        const $toast = $("#toast");

        $toast.text(message).addClass("show");
        clearTimeout(showToast.timer);

        showToast.timer = setTimeout(() => {
            $toast.removeClass("show");
        }, 2200);
    }

    function openVariantModal(product) {
        selectedVariantProduct = product;

        $("#variantTitle").text(product.name);
        $("#variantOptions").html(product.variants.map((variant, index) => `
            <button class="variant-option" data-variant="${index}">
                <span>${variant.name}</span>
                <strong>${peso(variant.price)}</strong>
            </button>
        `).join(""));

        $variantModal.addClass("show");
    }

    function closeVariantModal() {
        $variantModal.removeClass("show");
        selectedVariantProduct = null;
    }

    // CATEGORY SELECTION
    $categoryList.on("click", "[data-category]", function() {
        selectedCategory = $(this).attr("data-category");
        renderCategories();
        renderProducts();
    });

    // PRODUCT SELECTION
    $productsGrid.on("click", "[data-product]", function() {
        const productId = Number($(this).attr("data-product"));
        const product = products.find(item => item.id === productId);

        if (!product) return;

        if (product.variants && product.variants.length) {
            openVariantModal(product);
        } else {
            addToCart(product);
        }
    });

    // KEYBOARD PRODUCT SELECTION
    $productsGrid.on("keydown", "[data-product]", function(event) {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            $(this).trigger("click");
        }
    });

    // VARIANT SELECTION
    $("#variantOptions").on("click", "[data-variant]", function() {
        if (!selectedVariantProduct) return;

        const variantIndex = Number($(this).attr("data-variant"));
        const variant = selectedVariantProduct.variants[variantIndex];

        if (!variant) return;

        addToCart(selectedVariantProduct, variant);
        closeVariantModal();
    });

    // PRODUCT SEARCH
    $searchInput.on("input", renderProducts);

    // CART QUANTITY AND REMOVE
    $cartItems.on("click", "[data-action]", function() {
        const action = $(this).attr("data-action");
        const key = $(this).attr("data-key");
        const item = cart.find(item => item.key === key);

        if (!item) return;

        if (action === "increase") item.quantity++;
        if (action === "decrease") item.quantity--;

        if (action === "remove" || item.quantity <= 0) {
            cart = cart.filter(item => item.key !== key);
        }

        renderCart();
    });

    // CLEAR CART
    $("#clearCart").on("click", function() {
        if (!cart.length) return;

        if (confirm("Clear all items from the cart?")) {
            cart = [];
            renderCart();
            showToast("Cart cleared");
        }
    });



    // DISCOUNT PRESET SELECTION
    let selectedDiscountPreset = "Store Discount";
    let selectedDiscountItems = [];

    function renderDiscountItems() {
        const itemHtml = cart.map(item => {
            const selected = selectedDiscountItems.includes(item.key);

            return `
            <div class="discount-item-row">
                <div class="discount-item-info">
                    <strong>${item.name} x ${item.quantity}</strong>
                    <span>${item.variant || "Regular"} · ${peso(item.price * item.quantity)}</span>
                </div>
                <button type="button"
                    class="discount-item-select ${selected ? "active" : ""}"
                    data-discount-item="${item.key}">
                    ${selected ? "Selected" : "Select"}
                </button>
            </div>
        `;
        }).join("");

        $("#discountItemList, #soloParentItemList").html(
            itemHtml || '<p class="muted-row">No cart items available.</p>'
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
                preset === "PWD" ? "PWD ID" : "Senior Citizen ID"
            );
        } else if (preset === "NAAC") {
            $("#naacDiscountFields").prop("hidden", false);
        } else if (preset === "Solo Parent") {
            $("#soloParentDiscountFields").prop("hidden", false);
        }

        renderDiscountItems();
    }

    $(document).on("click", ".discount-preset", function() {
        selectedDiscountPreset = $(this).data("discount");

        $(".discount-preset").removeClass("active");
        $(this).addClass("active");

        showDiscountFields(selectedDiscountPreset);
    });

// SELECT CART ITEMS FOR DISCOUNT
    $(document).on("click", "[data-discount-item]", function() {
        const key = $(this).attr("data-discount-item");

        if (selectedDiscountItems.includes(key)) {
            selectedDiscountItems = selectedDiscountItems.filter(item => item !== key);
        } else {
            selectedDiscountItems.push(key);
        }

        renderDiscountItems();
    });

// UPDATE DISCOUNT SUFFIX
    $("#discountType").on("change", function() {
        $("#discountSuffix").text(
            $(this).val() === "percentage" ? "%" : "₱"
        );
    });

// INITIAL DISCOUNT FORM
    showDiscountFields("Store Discount");




    // CHECKOUT
    $// PAYMENT MODAL
    let selectedPaymentMethod = "Cash";
    let paymentDiscount = 0;
    let withholdingTaxEnabled = false;

    function getCartSubtotal() {
        return cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
    }

    function renderPaymentSummary() {
        const subtotal = getCartSubtotal();
        const discount = paymentDiscount;
        const taxableSubtotal = Math.max(0, subtotal - discount);
        const withholdingTax = withholdingTaxEnabled ? taxableSubtotal * 0.02 : 0;
        const amountDue = Math.max(0, taxableSubtotal - withholdingTax);

        $("#paymentSubtotal").text(peso(subtotal));
        $("#paymentDiscount").text("-" + peso(discount));
        $("#paymentWithholdingTax").text(peso(withholdingTax));
        $("#paymentAmountDue").text(peso(amountDue));

        return {
            subtotal,
            discount,
            withholdingTax,
            amountDue
        };
    }

    function openPaymentModal() {
        if (!cart.length) return;

        selectedPaymentMethod = "Cash";
        paymentDiscount = 0;
        withholdingTaxEnabled = false;

        $(".payment-method").removeClass("active");
        $('.payment-method[data-method="Cash"]').addClass("active");
        $("#withholdingTax").prop("checked", false);

        $("#paymentModal").addClass("active");
        renderPaymentSummary();
    }

    function closePaymentModal() {
        $("#paymentModal").removeClass("active");
    }

    // OPEN PAYMENT MODAL
    $("#checkout").on("click", function() {
        console.log("Checkout");
        openPaymentModal();
    });

    // CLOSE PAYMENT MODAL
    $("#closePaymentModal").on("click", closePaymentModal);

    $("#paymentModal").on("click", function(event) {
        if (event.target === this) {
            closePaymentModal();
        }
    });

    // PAYMENT METHOD SELECTION
    $(document).on("click", ".payment-method", function() {
        selectedPaymentMethod = $(this).attr("data-method");

        $(".payment-method").removeClass("active");
        $(this).addClass("active");
    });

    // WITHHOLDING TAX
    $("#withholdingTax").on("change", function() {
        withholdingTaxEnabled = $(this).is(":checked");
        renderPaymentSummary();
    });

    // DISCOUNT MODAL
    $("#openDiscountModal").on("click", function() {
        $("#discountModal").addClass("active");
    });

    $("#closeDiscountModal").on("click", function() {
        $("#discountModal").removeClass("active");
    });

    // APPLY DISCOUNT
    $("#applyDiscount").on("click", function() {
        const subtotal = getCartSubtotal();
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

        paymentDiscount = discountType === "percentage"
            ? subtotal * (discountValue / 100)
            : Math.min(discountValue, subtotal);

        $("#discountModal").removeClass("active");
        renderPaymentSummary();
        showToast("Discount applied successfully.");
    });

    // REMOVE DISCOUNT
    $("#removeDiscount").on("click", function() {
        paymentDiscount = 0;
        $("#discountValue").val("");
        renderPaymentSummary();
        showToast("Discount removed.");
    });

    // CONFIRM PAYMENT
    $("#confirmPayment").on("click", function() {
        if (!cart.length) return;

        const payment = renderPaymentSummary();

        if (payment.amountDue < 0) {
            showToast("Invalid payment amount.");
            return;
        }

        showToast(`Payment confirmed · ${selectedPaymentMethod} · ${peso(payment.amountDue)}`);

        // Connect this section to your order/payment API.
    });

    // SAVE ORDER
    $("#saveOrder").on("click", function() {
        if (!cart.length) return;
        showToast("Demo: connect this button to your order API.");
    });

    // CLOSE VARIANT MODAL
    $("#closeVariant").on("click", closeVariantModal);

    $variantModal.on("click", function(event) {
        if (event.target === this) {
            closeVariantModal();
        }
    });

    // BOTTOM NAVIGATION
    $(".bottom-nav").on("click", "[data-nav]", function() {
        const nav = $(this).attr("data-nav");

        $(".nav-btn").removeClass("active");
        $(this).addClass("active");

        if (nav !== "Customer") {
            showToast(`${nav} screen · connect your page or modal.`);
        }
    });

    // INITIALIZE POS
    renderCategories();
    renderProducts();
    renderCart();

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

});
