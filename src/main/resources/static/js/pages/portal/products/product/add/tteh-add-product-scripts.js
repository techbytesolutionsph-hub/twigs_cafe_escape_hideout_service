$(document).ready(function () {
    initializeDatePicker('.addProductForm [name="manufacturingDate"]', "Select manufacturing date");
    initializeDatePicker('.addProductForm [name="expirationDate"]', "Select expiration date");
    initializeDatePicker('.addProductForm [name="deliveryDate"]', "Select delivery date");
    initializeClientPhotoUpload();

    const form = $('.addProductForm');
    const variantsContainer = $('#productVariantsContainer');
    const inventorySwitch = $('#pos-product-inventory-enabled');
    const inventorySection = $('#productInventorySection');
    const variantFields = '.pos-product-variant-name, .pos-product-variant-selling-price';

    /* Inventory Item Selection */
    $('#pos-product-inventory-item').on('change', function () {
        const selectedItem = $(this).find(':selected');

        if (!$(this).val()) {
            $('#pos-product-sku, #pos-product-barcode').val('');
            generateProductIdentifiers();
            return;
        }

        $('#pos-product-name').val(selectedItem.data('item-name'));
        $('#pos-product-category').val(selectedItem.data('category')).trigger('change');
        $('#pos-product-unit').val(selectedItem.data('unit')).trigger('change');

        const branchCode = selectedItem.attr('data-branch');
        if (branchCode) {
            $('#pos-product-branch').val(branchCode).trigger('change');
        }

        $('#pos-product-price').val(selectedItem.data('unit-cost'));
        $('#pos-product-sku').val(selectedItem.data('sku'));
        $('#pos-product-barcode').val(selectedItem.data('barcode'));

        const imageUrl = selectedItem.attr('data-image');

        if (imageUrl) {
            $('#clientPhotoPreview').attr('src', imageUrl).show();
            $('#photoPlaceholder').hide();
            $('#choosePhotoBtn, #removePhotoBtn').hide();
            $('#photoDropZone').css({'pointer-events': 'none', 'cursor': 'default'});
        } else {
            $('#clientPhotoPreview').attr('src', '').hide();
            $('#photoPlaceholder').show();
            $('#choosePhotoBtn').show();
            $('#removePhotoBtn').hide();
            $('#photoDropZone').css({'pointer-events': '', 'cursor': ''});
        }
    });

    /* Required Field Validation */
    function validateRequiredField(field) {
        if (field.prop('disabled')) return true;

        const isInvalid = !field[0].checkValidity();
        field.toggleClass('is-invalid', isInvalid);
        field.toggleClass('is-valid', !isInvalid);

        const feedbackContainer = field.closest('.product-variant-field').length
            ? field.closest('.product-variant-field')
            : field.closest('.col-12, .col-md-6');

        feedbackContainer.find('.invalid-feedback').first().toggleClass('d-block', isInvalid);
        return !isInvalid;
    }

    form.on('input change', 'input[required], select[required]', function () {
        validateRequiredField($(this));
    });

    /* Toggle Product Variants */
    inventorySwitch.on('change', function () {
        const isEnabled = $(this).is(':checked');

        inventorySection.toggle(isEnabled);
        inventorySection.find(variantFields).prop({disabled: !isEnabled, required: isEnabled});

        if (!isEnabled) {
            inventorySection.find(variantFields).val('').removeClass('is-valid is-invalid');
            inventorySection.find('.invalid-feedback').removeClass('d-block');
        }
    });

    inventorySwitch.trigger('change');

    /* Add Variant */
    $('#btnAddProductVariant').on('click', function () {
        const isEnabled = inventorySwitch.is(':checked');

        const variantHtml = `
                        <div class="row product-variant-item align-items-start mb-2">
                            <div class="col-12 col-md-5 mt-2 mb-2 product-variant-field">
                                <label class="form-label text-sm fw-bold text-gray-700">Variant Name<span class="required">*</span></label>
                                <input type="text" class="form-control text-sm pos-product-variant-name" placeholder="e.g. Cold" required>
                                <div class="invalid-feedback">Please enter variant name.</div>
                            </div>
                            <div class="col-10 col-md-5 mt-2 mb-2 product-variant-field">
                                <label class="form-label text-sm fw-bold text-gray-700">Selling Price<span class="required">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text">₱</span>
                                    <input type="number" class="form-control text-sm pos-product-variant-selling-price" placeholder="0.00" min="0" step="0.01" required>
                                </div>
                                <div class="invalid-feedback">Please enter a selling price.</div>
                            </div>
                            <div class="col-12 col-md-2 mt-2 mb-2">
                                <button type="button" class="btn btn-remove-product-variant w-100" disabled>
                                    <i class="bi bi-trash"></i>
                                </button>
                            </div>
                        </div>
                    `;

        const newVariant = $(variantHtml);
        newVariant.find(variantFields).prop({disabled: !isEnabled, required: isEnabled});
        variantsContainer.append(newVariant);
        updateProductVariantButtons();
    });

    /* Remove Variant */
    variantsContainer.on('click', '.btn-remove-product-variant', function () {
        $(this).closest('.product-variant-item').remove();
        updateProductVariantButtons();
    });

    /* Update Remove Buttons */
    function updateProductVariantButtons() {
        const variants = variantsContainer.find('.product-variant-item');
        variants.find('.btn-remove-product-variant').prop('disabled', variants.length === 1);
    }

    updateProductVariantButtons();

    /* Get Product Variants */
    function getProductVariants() {
        if (!inventorySwitch.is(':checked')) return [];

        const variants = [];

        variantsContainer.find('.product-variant-item').each(function () {
            const variantName = $(this).find('.pos-product-variant-name').val().trim();
            const sellingPrice = $(this).find('.pos-product-variant-selling-price').val();

            variants.push({
                variantName: variantName,
                sellingPrice: Number(sellingPrice)
            });
        });

        return variants;
    }

    /* Submit Product */
    $('.submit-btn').on('click', function (event) {
        event.preventDefault();

        let isValid = true;
        const button = $(this);

        form.find('[required]:enabled').each(function () {
            if (!validateRequiredField($(this))) {
                isValid = false;
            }
        });

        if (!isValid) return;

        const url = button.attr('href');
        const method = button.data('method');
        const callback = '/app/portal/products';
        const request = buildProductRequest();

        console.log(url);
        console.log(method);
        console.log(callback);
        console.log(request);
        console.log('Form is valid.');

        submitRequest(request, url, method, callback);
    });

    /* Build Product Request */
    function buildProductRequest() {
        return {
            productName: $('#pos-product-name').val().trim(),
            branchCode: $('#pos-product-branch').val(),
            categoryCode: $('#pos-product-category').val(),
            productUnit: $('#pos-product-unit').val(),
            sellingPrice: Number($('#pos-product-price').val()),
            costPrice: $('#pos-product-cost-price').val() ? Number($('#pos-product-cost-price').val()) : null,
            sku: $('#pos-product-sku').val(),
            barcode: $('#pos-product-barcode').val(),
            productLink: $('#clientPhotoPreview').attr('src') || '',
            productFilename: $('#pos-product-inventory-item').find(':selected').attr('data-filename') || uploadedPhoto?.original_filename || '',
            variants: getProductVariants()
        };
    }

    /* Back Button */
    $('#back-product-btn').on('click', function (event) {
        event.preventDefault();

        const url = $(this).data('url');

        showConfirmPopup(
            'Leave this page?',
            'Your unsaved product data will be lost.',
            function () {
                window.location.href = url;
            }
        );
    });

    /* Generate Product Identifiers */
    function generateProductIdentifiers() {
        if ($('#pos-product-inventory-item').val()) return;

        const productName = $('#pos-product-name').val().trim();
        const categoryCode = $('#pos-product-category').val();

        if (!productName || !categoryCode) {
            $('#pos-product-sku, #pos-product-barcode').val('');
            return;
        }

        $.ajax({
            url: '/api/v1/product-inventory/generate-product-identifiers',
            type: 'GET',
            data: {
                productName: productName,
                categoryCode: categoryCode
            },
            success: function (response) {
                if ($('#pos-product-inventory-item').val()) return;

                $('#pos-product-sku').val(response.sku);
                $('#pos-product-barcode').val(response.barcode || '');
            },
            error: function (xhr) {
                console.error('Unable to generate product identifiers:', xhr);
            }
        });
    }

    $('#pos-product-name, #pos-product-category').on('input change', generateProductIdentifiers);
});