$(document).ready(function () {
    $(document).on('click', '.hide-from-pos-btn', function () {
        const productSku = $(this).data('product-sku');

        console.log('Selected product SKU:', productSku);

        showConfirmPopup(
            "Deactivate this item?",
            "This item will no longer be available for inventory monitoring.",
            function () {
                updateStatus(productSku, 'ACTIVE');
            }
        );
    });

    $(document).on('click', '.unhide-from-pos-btn', function () {
        const productSku = $(this).data('product-sku');

        console.log('Selected product SKU:', productSku);

        showConfirmPopup(
            "Activate this item?",
            "This item will be available for inventory monitoring again.",
            function() {
                updateStatus(productSku, 'INACTIVE');
            }
        );
    });

    function updateStatus(sku, status) {
        let endpoint = status === "ACTIVE" ? "/deactivate-item" : "/activate-item";

        $.ajax({
            url: "/api/v1/product-inventory" + endpoint,
            type: "PUT",
            data: { sku: sku },
            success: function(response) {
                showSuccessThenRedirectPopup("Success", response.returnMessage, function() {
                    window.location.href = "/app/portal/inventory-stock";
                });
            },
            error: function(xhr) {
                let msg = status === "ACTIVE" ? "Unable to deactivate item." : "Unable to activate item.";
                if (xhr.responseJSON) {
                    msg = xhr.responseJSON.returnMessage || xhr.responseJSON.message || msg;
                }
                showErrorPopup("Error", msg);
            }
        });
    }
});