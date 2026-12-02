$(document).ready(function () {

    /* Submit category */
    $(document).on('click', '.submit-btn', function (event) {
        event.preventDefault();

        const button = $(this);
        const form = button.closest('form');

        if (!validateProductCategoryForm(form)) {
            return;
        }

        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/categories";

        const request = buildRequest();

        submitRequest(request, url, method, callback);
    });

    function buildRequest() {
        return {
            categoryName: $('#pos-category-name').val().trim(),
            description: $('#pos-category-description').val().trim()
        };
    }

    function validateProductCategoryForm(form) {
        let isValid = true;

        form.find('[required]:visible').each(function () {
            if (!validateField($(this))) {
                isValid = false;
            }
        });

        return isValid;
    }

    function validateField(field) {
        const value = field.val()?.toString().trim() || '';
        const isValid = value !== '';

        field.toggleClass('is-invalid', !isValid);
        field.toggleClass('is-valid', isValid);

        field.closest('.col-12')
            .find('.invalid-feedback')
            .first()
            .toggle(!isValid);

        return isValid;
    }

    $(document).on('input change',
        '.addProductCategoryForm input[required], ' +
        '.addProductCategoryForm select[required], ' +
        '.addProductCategoryForm textarea[required]',
        function () {
            validateField($(this));
        }
    );

    /* Reset validation when modal is closed */
    $('#addCategoryModal').on('hidden.bs.modal', function () {
        const form = $(this).find('.addProductCategoryForm');
        form[0].reset();
        form.find('.is-invalid, .is-valid').removeClass('is-invalid is-valid');
        form.find('.invalid-feedback').hide();
    });
});