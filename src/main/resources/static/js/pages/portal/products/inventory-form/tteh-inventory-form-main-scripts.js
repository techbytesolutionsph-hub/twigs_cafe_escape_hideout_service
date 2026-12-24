$(document).ready(function () {

    $(document).on('input', '.actual-closing', function () {
        const input = $(this);
        const row = input.closest('tr');

        const openingStock = parseFloat(
            row.find('[name$=".openingStock"]').val()
        ) || 0;

        const closingStock = parseFloat(input.val());

        if (input.val() === '') return;

        if (closingStock < 0) {
            input.val(0);
            return;
        }

        if (closingStock > openingStock) {
            input.val(openingStock);

            showWarningPopup('Invalid Closing Stock', 'Closing stock cannot be higher than opening stock.')
        }
    });

    $('.inventory-row').each(function () {
        calculateRestockQuantity($(this));
    });

    $(document).on('input change', '.actual-closing', function () {
        calculateRestockQuantity($(this).closest('.inventory-row'));
    });


    /* HANDLING AREA FILTER */
    $('#handlingAreaFilter').select2({
        placeholder: 'Select handling areas',
        closeOnSelect: false,
        width: '100%'
    });

    /* INVENTORY SEARCH */
    $('#inventorySearch').on('input', function () {
        const searchValue = $(this).val().toLowerCase();
        let visibleCount = 0;

        $('.inventory-row').each(function () {
            const row = $(this);

            const itemName = row
                .find('.inventory-item-name')
                .text()
                .toLowerCase();

            const matches = itemName.includes(searchValue);

            row.toggle(matches);

            if (matches) {
                visibleCount++;
            }
        });

        $('#totalItems').text(visibleCount);
    });

    /* INITIAL ITEM COUNT */
    $('#totalItems').text($('.inventory-row').length);

});

/* WEEK DATE COMPUTATION */
function getWeekDates(dateString) {
    const date = new Date(dateString + 'T00:00:00');
    const day = date.getDay();
    const diffToMonday = day === 0 ? -6 : 1 - day;

    const monday = new Date(date);
    monday.setDate(date.getDate() + diffToMonday);

    const sunday = new Date(monday);
    sunday.setDate(monday.getDate() + 6);

    const formatDate = date =>
        date.getFullYear() + '-' +
        String(date.getMonth() + 1).padStart(2, '0') + '-' +
        String(date.getDate()).padStart(2, '0');

    return {
        weekStartDate: formatDate(monday),
        weekEndDate: formatDate(sunday)
    };
}

/* STOCK VALUE NORMALIZATION */
function normalizeStockValue(value) {
    const number = parseFloat(value);
    return isNaN(number) ? 0 : number;
}

/* INVENTORY REQUEST BUILDER */
function buildInventoryRequest(finalized) {
    const inventoryDate = $('input[name="inventoryDate"]').val();
    const weekDates = getWeekDates(inventoryDate);

    const items = [];

    $('.inventory-row').each(function () {
        const row = $(this);

        items.push({
            inventoryItemId: Number(row.find('[name$=".inventoryItemId"]').val()),
            inventoryUnit: row.find('.inventory-unit').data('unit'),
            openingStock: normalizeStockValue(row.find('[name$=".openingStock"]').val()),
            maximumStock: parseFloat(row.find('.maximum-stock').val()) || 0,
            lowStock: parseFloat(row.find('.low-stock').val()) || 0,
            restockQuantity: parseFloat(row.find('.restock-quantity').val()) || 0,
            closingStock: normalizeStockValue(row.find('[name$=".closingStock"]').val()),
            finalized: finalized
        });
    });

    return {
        branchCode: $('input[name="branchCode"]').val(),
        finalized: finalized,
        inventoryDate: inventoryDate,
        weekStartDate: weekDates.weekStartDate,
        weekEndDate: weekDates.weekEndDate,
        handlingAreas: $('#handlingAreaFilter').val() || [],
        items: items
    };
}

/* SAVE DRAFT */
function getSavedInventoryRequest() {
    return buildInventoryRequest(false);
}

function submitSavedDraftInventory() {
    if (!validateClosingStock()) return;

    const request = getSavedInventoryRequest();
    saveUpdateDailyInventoryForm(request);
}

function saveUpdateDailyInventoryForm(request){
    $.ajax({
        url: '/api/v1/product-inventory/save-update-daily-inventory-form',
        type: 'POST',
        contentType: "application/json",
        data: JSON.stringify(request),
        success: function (response, textStatus, xhr) {
            showSuccessThenRedirectPopup(
                "Success",
                response.returnMessage,
                () => {
                    window.location.href = '/app/portal/inventory-form';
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

/* FINALIZE INVENTORY */
function getSubmitFinalizedInventoryRequest() {
    return buildInventoryRequest(true);
}

function confirmFinalizedInventory() {

    if (!validateClosingStock()) return;

    showConfirmPopup(
        "Finalize Daily Inventory?",
        "Once finalized, this inventory record can no longer be edited.",
        function () {
            const request = getSubmitFinalizedInventoryRequest();
            console.log('Finalized Inventory');
            console.log(request);

            saveUpdateDailyInventoryForm(request);
        }
    );
}

function calculateRestockQuantity(row) {
    const closingInput = row.find('.actual-closing');
    const closingValue = String(closingInput.val() ?? '').trim();
    const restockInput = row.find('.restock-quantity');

    // Do not calculate until Closing Stock is entered.
    if (closingValue === '') {
        restockInput.val('');
        restockInput.css({
            color: '#718078',
            fontWeight: '400'
        });
        return;
    }

    const maximumStock = normalizeStockValue(
        row.find('td:nth-child(3) input').val()
    );

    const lowStock = normalizeStockValue(
        row.find('td:nth-child(4) input').val()
    );

    const currentStock = normalizeStockValue(closingValue);
    const restockQuantity = Math.max(0, maximumStock - currentStock);
    const needsAttention = currentStock <= lowStock;

    restockInput.val(restockQuantity);
    restockInput.css({
        color: needsAttention ? '#dc3545' : '#718078',
        fontWeight: needsAttention ? '700' : '400'
    });
}

function validateClosingStock() {
    const inputs = document.querySelectorAll('.actual-closing:not([readonly])');

    for (const input of inputs) {
        if (input.value.trim() === '') {
            input.setCustomValidity('Please enter the actual closing stock.');
            input.reportValidity();
            input.focus();
            input.setCustomValidity('');
            return false;
        }

        if (Number(input.value) < 0) {
            input.setCustomValidity('Closing stock cannot be negative.');
            input.reportValidity();
            input.focus();
            input.setCustomValidity('');
            return false;
        }
    }

    return true;
}