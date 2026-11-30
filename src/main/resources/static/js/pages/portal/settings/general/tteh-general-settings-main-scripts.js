$(document).ready(function () {

    $('#addShopBranchModal').on('hidden.bs.modal', function () {
        $(this).find('input')
            .removeClass('is-valid is-invalid')
            .val('');

        $(this).find('.invalid-feedback').hide();
    });

    $(document).on('click', '.submit-btn', function (event) {
        event.preventDefault();

        let isValid = true;
        const form = $('#addShopBranchModal');

        form.find('[required]:visible').each(function () {
            const field = $(this);
            const value = field.val().trim();

            field.toggleClass('is-invalid', !value);
            field.toggleClass('is-valid', !!value);
            field.nextAll('.invalid-feedback').first().toggle(!value);

            if (!value) isValid = false;
        });

        if (!isValid) return;

        const button = $(this);
        button.closest('form');

        const request = buildRequest();
        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/general-settings";

        console.log(url);
        console.log(method);
        console.log(callback);
        console.log(request);

        submitRequest(request, url, method, callback);
        // AJAX submission here
    });

    $('#addShopBranchModal').on('input', '[required]', function () {
        const field = $(this);
        const isValid = field.val().trim() !== '';

        field.toggleClass('is-invalid', !isValid);
        field.toggleClass('is-valid', isValid);
        field.nextAll('.invalid-feedback').first().toggle(!isValid);
    });

    function buildRequest() {
        const branchName = $('#tteh-branch-name').val().trim();

        return {
            branchName: branchName,
            address: $('#tteh-branch-address').val().trim(),
            branchCode: "TTEH_" + branchName.replace(/\s+/g, '_').toUpperCase()
        };
    }
});