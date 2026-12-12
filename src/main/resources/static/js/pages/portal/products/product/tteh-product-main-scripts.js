$(document).ready(function () {

    $(document).on('click', '.hide-from-pos-btn', function () {
        const productSku = $(this).data('product-sku');

        console.log('Selected product SKU:', productSku);

        showConfirmPopup(
            "Hide product from POS?",
            "This product will no longer be available for POS transactions.",
            function () {
                updateStatus(productSku, 'ACTIVE');
            }
        );
    });

    $(document).on('click', '.unhide-from-pos-btn', function () {
        const productSku = $(this).data('product-sku');

        console.log('Selected product SKU:', productSku);

        showConfirmPopup(
            "Unhide product from POS?",
            "This product will become available for POS transactions again.",
            function() {
                updateStatus(productSku, 'INACTIVE');
            }
        );
    });

    function updateStatus(sku, status) {
        let endpoint = status === "ACTIVE" ? "/deactivate-product" : "/activate-product";

        $.ajax({
            url: "/api/v1/product-inventory" + endpoint,
            type: "PUT",
            data: { sku: sku },
            success: function(response) {
                showSuccessThenRedirectPopup("Success", response.returnMessage, function() {
                    window.location.href = "/app/portal/products";
                });
            },
            error: function(xhr) {
                let msg = status === "ACTIVE" ? "Unable to deactivate product." : "Unable to activate product.";
                if (xhr.responseJSON) {
                    msg = xhr.responseJSON.returnMessage || xhr.responseJSON.message || msg;
                }
                showErrorPopup("Error", msg);
            }
        });
    }

    $('.product-barcode').each(function () {
        const barcode = $(this).attr('data-barcode');
        if (barcode) {
            JsBarcode(this, barcode, {
                format: 'CODE128',
                width: 0.8,
                height: 22,
                displayValue: true,
                fontSize: 9,
                margin: 1,
                textMargin: 1
            });
        }
    });
});