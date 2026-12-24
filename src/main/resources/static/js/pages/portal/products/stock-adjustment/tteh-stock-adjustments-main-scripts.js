$(document).ready(function () {

    const $form = $('#stock-adjustment-form');

    /* ADJUSTMENT TYPE */
    function updateAdjustmentType(type) {

        $('#adjustmentType').val(type);

        $('.adjustment-type-option').removeClass('active');

        $('.adjustment-type-option[data-type="' + type + '"]')
            .addClass('active');

        const isAdd = type === 'ADD_STOCK';

        /* Update summary label */
        $('#summaryType').text(
            isAdd ? 'Add Stock' : 'Wastage'
        );

        /* Update reason options */
        $('#adjustmentReason optgroup').each(function () {
            const groupType = $(this).data('type');
            const selected = groupType === type;
            $(this).prop('disabled', !selected);
            $(this).find('option').prop('disabled', !selected);
        });

        /* Reset selected reason when switching types */
        $('#adjustmentReason').val('');

        /* Update summary appearance */
        $('.adjustment-summary')
            .toggleClass('wastage-summary', !isAdd);

        /* Update button label */
        $('.btn-adjustment-primary').html(
            '<i class="bi bi-floppy me-1"></i> Save ' +
            (isAdd ? 'Stock Addition' : 'Wastage')
        );

        updateAdjustmentSummary();
    }

    $('.adjustment-type-option').on('click', function () {
        const type = $(this).data('type');
        updateAdjustmentType(type);
    });


    /* =========================================
       INVENTORY ITEM UNIT
    ========================================= */

    $('#inventoryItemId').on('change', function() {

        const selectedOption = $(this).find(':selected');

        const inventoryUnit = selectedOption.data('unit') || '';
        const singularUnit = selectedOption.data('unit-abbreviation') || '';
        const pluralUnit = selectedOption.data('plural-unit') || '';

        $('#adjustmentUnit').val(inventoryUnit);

        updateUnitDisplay(singularUnit, pluralUnit);

        updateAdjustmentSummary();
    });

    function updateUnitDisplay(singularUnit, pluralUnit) {

        const quantity = parseFloat(
            $('#adjustmentQuantity').val()
        );

        if (!singularUnit) {
            $('#adjustmentUnit').val('');
            return;
        }

        const unit = quantity === 1
            ? singularUnit
            : (pluralUnit || singularUnit);

        $('#adjustmentUnit').val(unit);
    }


    /* ADJUSTMENT SUMMARY */
    $('#adjustmentQuantity').on('input change', function () {
        updateAdjustmentSummary();
    });

    function updateAdjustmentSummary() {

        const type = $('#adjustmentType').val();
        const quantity = parseFloat($('#adjustmentQuantity').val()) || 0;
        const unit = $('#adjustmentUnit').val() || 'unit';
        const sign = type === 'ADD_STOCK' ? '+' : '-';
        const formattedQuantity = Number(quantity.toFixed(3));

        $('#summaryQuantity').text(sign + formattedQuantity + ' ' + unit);
    }


    /* ADJUSTMENT HISTORY SEARCH */
    $('#adjustmentHistorySearch').on('input', function () {

        const searchValue = $(this).val().toLowerCase();

        $('.adjustment-history-row').each(function () {
            const rowText = $(this).text().toLowerCase();
            $(this).toggle(rowText.includes(searchValue));
        });
    });


    /* FORM RESET */
    $('#resetAdjustment').on('click', function () {

        setTimeout(function () {
            updateAdjustmentType('ADD_STOCK');
            $('#adjustmentUnit').val('');
            updateAdjustmentSummary();
        }, 0);
    });


    /* REQUEST BUILDER */
    function buildAdjustmentRequest() {

        const selectedOption = $('#inventoryItemId')
            .find(':selected');

        return {
            id: Number($('#inventoryItemId').val()),
            branchCode: $('input[name="branchCode"]').val(),
            adjustmentDate: $('#adjustmentDate').val(),
            adjustmentType: $('#adjustmentType').val(),
            quantity: Number($('#adjustmentQuantity').val()),
            inventoryUnit: selectedOption.data('unit'),
            reason: $('#adjustmentReason').val(),
            remarks: $('#adjustmentRemarks').val().trim()
        };
    }


    /* FORM SUBMISSION */
    $form.on('submit', function(event) {
        event.preventDefault();

        const selectedButton = $('.adjustment-type-option.active');

        if (selectedButton.length === 0) {
            alert('Please select Add Stock or Wastage.');
            return;
        }

        const selectedType = selectedButton.data('type');

        $('#adjustmentType').val(selectedType);

        const form = this;

        if (!form.checkValidity()) {
            form.reportValidity();
            return;
        }

        const quantity = Number($('#adjustmentQuantity').val());

        if (!Number.isFinite(quantity) || quantity <= 0) {
            showWarningPopup('Invalid Quantity', 'Please enter a valid quantity greater than zero.')
            return;
        }

        const request = buildAdjustmentRequest();

        console.log('Stock Adjustment Request:');
        console.log(request);

        saveUpdateDailyInventoryForm(request);
    });

    /* INITIALIZATION */
    updateAdjustmentType('ADD_STOCK');

    function saveUpdateDailyInventoryForm(request){
        $.ajax({
            url: '/api/v1/product-inventory/add-stock-adjustment',
            type: 'POST',
            contentType: "application/json",
            data: JSON.stringify(request),
            success: function (response, textStatus, xhr) {
                showSuccessThenRedirectPopup(
                    "Success",
                    response.returnMessage,
                    () => {
                        window.location.href = '/app/portal/stock-adjustments';
                    }
                );
            },
            error: function (xhr) {
                let message = xhr.responseJSON.message;
                if (xhr.responseJSON && xhr.responseJSON.message) {
                    message = xhr.responseJSON.message;
                }
                showErrorPopup("Error", message);
            }
        });
    }

});