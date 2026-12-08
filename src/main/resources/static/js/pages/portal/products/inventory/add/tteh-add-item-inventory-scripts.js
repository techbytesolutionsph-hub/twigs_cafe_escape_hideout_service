$(document).ready(function () {
    initializeDatePicker('.addItemForm [name="manufacturingDate"]', "Select manufacturing date");
    initializeDatePicker('.addItemForm [name="expirationDate"]', "Select expiration date");
    initializeDatePicker('.addItemForm [name="deliveryDate"]', "Select delivery date");

    /* Initialized Image Upload */
    initializeClientPhotoUpload();

    $('#pos-item-inventory-enabled').on('change', function () {
        const isEnabled = $(this).is(':checked');

        const sections = [
            $('#itemInventorySection'),
            $('#receivingInformationSection')
        ];

        sections.forEach(function ($section) {
            $section.toggle(isEnabled);

            $section.find('input, select, textarea').each(function () {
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

    $('#pos-item-inventory-enabled').trigger('change');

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
            categoryCode: getValue('#pos-item-category'),
            itemSource: getValue('#pos-item-source'),
            sku: getValue('#pos-item-sku'),
            barcode: getValue('#pos-item-barcode'),
            description: getValue('#pos-item-description'),

            /* Inventory Settings */
            inventoryUnit: getValue('#pos-item-unit'),
            openingStock: getNumber('#pos-item-opening-stock'),
            lowStock: getNumber('#pos-item-low-stock'),
            storageLocation: getValue('#pos-item-storage-location'),

            /* Supplier Information */
            inventoryEnabled: inventoryEnabled,
            supplierCode: inventoryEnabled
                ? getValue('#pos-item-supplier')
                : null,
            purchaseUnit: inventoryEnabled
                ? getValue('#pos-item-purchase-unit')
                : null,
            unitCost: inventoryEnabled
                ? getNumber('#pos-item-unit-cost')
                : null,
            conversionQuantity: inventoryEnabled
                ? getNumber('#pos-item-conversion-quantity')
                : null,

            /* Receiving Information */
            deliveryDate: inventoryEnabled
                ? getValue('#pos-item-delivery-date')
                : null,
            invoiceNumber: inventoryEnabled
                ? getValue('#pos-item-invoice-no')
                : null,
            manufacturingDate: inventoryEnabled
                ? getValue('#pos-item-manufacturing-date')
                : null,
            expirationDate: inventoryEnabled
                ? getValue('#pos-item-expiration-date')
                : null,
            itemLink: $("#clientPhotoPreview").attr("src") || "",
            itemFilename: uploadedPhoto?.original_filename || ""
        };
    }
});