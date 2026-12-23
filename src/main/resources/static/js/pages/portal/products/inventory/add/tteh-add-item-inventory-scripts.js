$(document).ready(function () {
    initializeDatePicker('.addItemForm [name="expirationDate"]', "Select expiration date");

    /* Initialized Image Upload */
    initializeClientPhotoUpload();

    $('#pos-item-inventory-enabled').on('change', function() {
        const isEnabled = $(this).is(':checked');

        const sections = [
            $('#itemInventorySection')
        ];

        sections.forEach(function($section) {
            $section.toggle(isEnabled);

            $section.find('input, select, textarea').each(function() {
                const $field = $(this);
                const isInvoiceNumber = $field.is('#pos-item-invoice-no');

                $field.prop('disabled', !isEnabled);
                $field.prop('required', isEnabled && !isInvoiceNumber);

                if (!isEnabled) {
                    $field.val('');
                    $field.removeClass('is-valid is-invalid');
                    $field.closest('.col-12')
                        .find('.invalid-feedback')
                        .first()
                        .hide();
                }
            });
        });
    });

    /* Initialize toggle state on a page load */
    $('#pos-item-inventory-enabled').trigger('change');

    function calculateConversionUnitCost() {
        const isEnabled = $('#pos-item-inventory-enabled').is(':checked');

        const purchaseUnitCost = parseFloat($('#pos-item-purchase-unit-cost').val());
        const conversionQuantity = parseFloat($('#pos-item-conversion-quantity').val());

        const $conversionUnitCost = $('#pos-item-conversion-unit-cost');

        /* Remove validation error */
        $conversionUnitCost.removeClass('is-invalid');
        $conversionUnitCost.closest('.col-12')
            .find('.invalid-feedback')
            .hide();


        if (isEnabled &&
            !isNaN(purchaseUnitCost) && purchaseUnitCost >= 0 &&
            !isNaN(conversionQuantity) && conversionQuantity > 0) {

            const conversionCost = purchaseUnitCost / conversionQuantity;

            $conversionUnitCost.val(conversionCost.toFixed(2));
        } else {
            $conversionUnitCost.val('');
        }
    }

    /* Recalculate when values change */
    $('#pos-item-purchase-unit-cost, #pos-item-conversion-quantity')
        .on('input change', calculateConversionUnitCost);

    function syncInventoryToPurchaseFields() {
        const inventoryUnit = $('#pos-item-unit').val();
        const unitPrice = $('#pos-item-unit-price').val();
        const openingStock = $('#pos-item-opening-stock').val();

        /* Inventory Settings → Supplier & Purchase Information */
        $('#pos-item-purchase-unit').val(inventoryUnit);
        $('#pos-item-purchase-quantity').val(openingStock);
        $('#pos-item-purchase-unit-cost').val(unitPrice);

        /* Recalculate conversion unit cost */
        calculateConversionUnitCost();
    }

    /* Automatically synchronize inventory settings with purchase information */
    $('#pos-item-unit, #pos-item-unit-price, #pos-item-opening-stock')
        .on('input change', syncInventoryToPurchaseFields);

    /* Initialize purchase information based on inventory settings */
    syncInventoryToPurchaseFields();

    /* Recalculate when the inventory toggle changes */
    $('#pos-item-inventory-enabled')
        .on('change', calculateConversionUnitCost);

    function updateConversionLabel() {
        const purchaseUnit = $('#pos-item-conversion-unit').val();

        const labels = {
            PIECE: 'pcs/piece',
            SLICE: 'slices/unit',
            BOX: 'pcs/box',
            BOTTLE: 'bottles/case',
            PACK: 'pcs/pack',
            SACK: 'pcs/sack',
            KILOGRAM: 'grams/kg',
            GRAM: 'grams/pack',
            LITER: 'ml/liter',
            MILLILITER: 'ml/bottle',
            COMBO: 'servings/batch'
        };

        $('#pos-item-conversion-label').text(
            labels[purchaseUnit] || 'units'
        );
    }

    $('#pos-item-conversion-unit').on('change', updateConversionLabel);

    updateConversionLabel();

    /* Remove validation error when the field has a value */
    $(document).on('input change', '.addItemForm input[required], .addItemForm select[required]', function () {
        const field = $(this);
        const value = field.val();

        const isEmpty = value === null || value.toString().trim() === '';

        field.toggleClass('is-invalid', isEmpty);
        field.toggleClass('is-valid', !isEmpty);

        field.closest('.col-12')
            .find('.invalid-feedback')
            .first()
            .toggle(isEmpty);
    });

    function generateProductIdentifiers() {
        const productName = $('#pos-item-name').val().trim();
        const categoryCode = $('#pos-item-category').val();

        if (!productName || !categoryCode) {
            $('#pos-item-sku').val('');
            $('#pos-item-barcode').val('');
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
                $('#pos-item-sku').val(response.sku);
                $('#pos-item-barcode').val(response.barcode || '');
            },
            error: function (xhr) {
                console.error('Unable to generate product identifiers:', xhr);
            }
        });
    }

    $('#pos-item-name, #pos-item-category').on(
        'input change',
        generateProductIdentifiers
    );

    $(document).on('click', '.submit-btn', function (event) {
        event.preventDefault();

        let isValid = true;

        const button = $(this);
        const form = $('.addItemForm');

        /* Validate only enabled and required fields */
        form.find('[required]:enabled').each(function () {
            const field = $(this);
            const value = field.val();

            const invalid = value === null || value.toString().trim() === '';

            field.toggleClass('is-invalid', invalid);
            field.toggleClass('is-valid', !invalid);

            field.closest('.col-12')
                .find('.invalid-feedback')
                .first()
                .toggle(invalid);

            if (invalid) {
                isValid = false;
            }
        });

        if (!isValid) {
            return;
        }

        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/inventory-stock";
        const request = buildInventoryRequest();
        console.log(request);

        submitRequest(request, url, method, callback);
    });

    $('#back-item-btn').on('click', function (e) {
        e.preventDefault();

        const url = $(this).data('url');
        console.log(url);

        showConfirmPopup(
            'Leave this page?',
            'Your unsaved inventory data will be lost.',
            function () {
                window.location.href = url;
            }
        );
    });

    function buildInventoryRequest() {

        const inventoryEnabled = $('#pos-item-inventory-enabled').is(':checked');

        const getValue = (selector) => {
            const value = $(selector).val();
            return value ? value.trim() : null;
        };

        const getNumber = (selector) => {
            const value = $(selector).val();
            return value !== '' && value !== null ? Number(value) : 0;
        };

        return {
            /* Item Information */
            itemName: getValue('#pos-item-name'),
            branchCode: getValue('#pos-item-branch'),
            invoiceNumber: getValue('#pos-item-supplier-invoice-no'),
            categoryCode: getValue('#pos-item-category'),
            storageLocation: getValue('#pos-item-storage-location'),
            inventoryHandlingArea: getValue('#pos-item-inventory-handling-area'),
            sku: getValue('#pos-item-sku'),
            barcode: getValue('#pos-item-barcode'),
            description: getValue('#pos-item-description'),

            /* Inventory Settings */
            inventoryUnit: getValue('#pos-item-unit'),
            unitPrice: getNumber('#pos-item-unit-price'),
            maximumStock: getNumber('#pos-item-max-stock'),
            lowStock: getNumber('#pos-item-low-stock'),
            openingStock: getNumber('#pos-item-opening-stock'),
            expirationDate: getValue('#pos-item-expiration-date'),
            isPerishable: $('#pos-item-perishable').is(':checked'),
            trackStock: $('#pos-item-track-stock').is(':checked'),

            /* Supplier Information */
            inventoryEnabled: inventoryEnabled,
            supplierCode: inventoryEnabled
                ? getValue('#pos-item-supplier')
                : null,
            purchaseUnit: inventoryEnabled
                ? getValue('#pos-item-purchase-unit')
                : null,
            purchaseQuantity: inventoryEnabled
                ? getNumber('#pos-item-purchase-quantity')
                : null,
            purchaseUnitCost: inventoryEnabled
                ? getNumber('#pos-item-purchase-unit-cost')
                : null,
            conversionUnit: inventoryEnabled
                ? getValue('#pos-item-conversion-unit')
                : null,
            conversionQuantity: inventoryEnabled
                ? getNumber('#pos-item-conversion-quantity')
                : null,
            conversionUnitCost: inventoryEnabled
                ? getNumber('#pos-item-conversion-unit-cost')
                : null,

            itemLink: $("#clientPhotoPreview").attr("src") || "",
            itemFilename: uploadedPhoto?.original_filename || ""
        };
    }
});