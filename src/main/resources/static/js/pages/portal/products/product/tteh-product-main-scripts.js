$(document).ready(function () {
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