$(document).ready(function () {

    const validPaymentTerms = [
        "CASH",
        "COD",
        "NET_7",
        "NET_15",
        "PREPAID"
    ];

    $('#addSupplierModal').on('hidden.bs.modal', function () {
        const form = $(this).find('.addSupplierForm');

        form[0].reset();

        form.find('.is-invalid, .is-valid')
            .removeClass('is-invalid is-valid');

        form.find('.invalid-feedback').hide();
    });

    $(document).on('input change', '.addSupplierForm input[required], .addSupplierForm select[required]',
        function () {

            const field = $(this);
            const value = field.val();

            let isValid = value !== null && value.toString().trim() !== '';

            /* Validate payment terms against allowed values */
            if (field.attr('id') === 'pos-supplier-payment-terms') {
                isValid = validPaymentTerms.includes(value);
            }

            field.toggleClass('is-invalid', !isValid);
            field.toggleClass('is-valid', isValid);

            field.closest('.col-12')
                .find('.invalid-feedback')
                .first()
                .toggle(!isValid);
        }
    );

    $(document).on('click', '.submit-btn', function (event) {
        event.preventDefault();

        let isValid = true;
        const form = $('.addSupplierForm');

        form.find('[required]:visible').each(function () {

            const field = $(this);
            const value = field.val();

            let fieldValid = value !== null &&
                value.toString().trim() !== '';

            if (field.attr('id') === 'pos-supplier-payment-terms') {
                fieldValid = validPaymentTerms.includes(value);
            }

            field.toggleClass('is-invalid', !fieldValid);
            field.toggleClass('is-valid', fieldValid);

            field.closest('.col-12')
                .find('.invalid-feedback')
                .first()
                .toggle(!fieldValid);

            if (!fieldValid) {
                isValid = false;
            }
        });

        if (!isValid) return;

        const button = $(this);
        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/suppliers";
        const request = buildRequest();

        submitRequest(request, url, method, callback);
    });

    function buildRequest() {
        return {
            supplierName: $('#pos-supplier-name').val(),
            contactPerson: $('#pos-supplier-contact-person').val(),
            email: $('#pos-supplier-email').val().trim(),
            phoneNumber: $('#pos-supplier-phone-no').val(),
            address: $('#pos-supplier-address').val(),
            paymentTerms: $('#pos-supplier-payment-terms').val(),
            notes: $('#pos-supplier-notes').val()
        };
    }
});