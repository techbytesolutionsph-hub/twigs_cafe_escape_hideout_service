/* ========================================
*          TRANSACTIONS VIEW
*======================================== */
let transactionStartPicker = null;
let transactionEndPicker = null;

const $transactionsView = $('#transactionsView');
const $closeTransactions = $('#closeTransactions');
const $transactionsTableBody = $('#transactionsTableBody');
const $transactionsLoadingState = $('#transactionsLoadingState');
const $transactionsEmptyState = $('#transactionsEmptyState');

const $transactionNavButtons = $('.nav-btn');

const TRANSACTIONS_API = '/api/v1/pos/get-transactions';

let transactions = [];
let transactionsLoading = false;


/* POS ELEMENT DISPLAY REFERENCES */
const transactionPosElements = [
    $('.category-panel'),
    $('.products-area'),
    $('.cart-panel')
];

let transactionOriginalDisplays = [];


/* HELPERS */
function escapeTransactionHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, char => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[char]);
}

function formatTransactionCurrency(value) {
    return new Intl.NumberFormat('en-PH', {
        style: 'currency',
        currency: 'PHP',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(Number(value) || 0);
}

function formatTransactionDate(value) {

    if (!value) return '-';

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
        return '-';
    }

    return date.toLocaleString('en-PH', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    });
}

function formatTransactionStatus(status) {
    return String(status || '-')
        .toLowerCase()
        .replace(/_/g, ' ')
        .replace(/\b\w/g, char => char.toUpperCase());
}

function getTransactionStatusClass(status) {
    return String(status || '')
        .toLowerCase()
        .replace(/_/g, '-');
}

function getTransactionItemCount(transaction) {

    if (transaction.itemCount != null) {
        return Number(transaction.itemCount) || 0;
    }

    if (!Array.isArray(transaction.items)) {
        return 0;
    }

    return transaction.items.reduce((total, item) => {
        return total + (Number(item.quantity) || 0);
    }, 0);
}


/* HIDE POS ELEMENTS */
function hideTransactionPosElements() {

    if (transactionOriginalDisplays.length > 0) {
        return;
    }

    transactionPosElements.forEach($element => {
        $element.each(function () {
            transactionOriginalDisplays.push({
                element: this,
                display: this.style.display
            });

            this.style.display = 'none';
        });
    });
}


/* RESTORE POS ELEMENTS */
function restoreTransactionPosElements() {

    transactionOriginalDisplays.forEach(item => {
        item.element.style.display = item.display;
    });

    transactionOriginalDisplays = [];
}

/* TRANSACTIONS CUSTOM CALENDAR */
function initializeTransactionCalendars() {

    if (transactionStartPicker && transactionEndPicker) {
        return;
    }

    transactionStartPicker = flatpickr('#transactionStartDate', {
        dateFormat: 'Y-m-d',
        altInput: true,
        altFormat: 'M j, Y',
        allowInput: false,
        disableMobile: true,

        onChange: function (selectedDates) {
            if (!transactionEndPicker) {
                return;
            }
            transactionEndPicker.set('minDate',
                selectedDates.length ? selectedDates[0] : null
            );
        }
    });

    transactionEndPicker = flatpickr('#transactionEndDate', {
        dateFormat: 'Y-m-d',
        altInput: true,
        altFormat: 'M j, Y',
        allowInput: false,
        disableMobile: true,

        onChange: function (selectedDates) {
            if (!transactionStartPicker) {
                return;
            }

            transactionStartPicker.set('maxDate',
                selectedDates.length ? selectedDates[0] : null
            );
        }
    });
}

function setDefaultTransactionDate() {

    if (!transactionStartPicker || !transactionEndPicker) {
        return;
    }

    const today = new Date();

    /* Clear previous date restrictions. */
    transactionStartPicker.set('maxDate', null);
    transactionEndPicker.set('minDate', null);

    /* Default both dates to today. */
    transactionStartPicker.setDate(today, false);
    transactionEndPicker.setDate(today, false);
}


/* TRANSACTION EMPTY STATE */
function showTransactionEmptyState(title, message) {

    $transactionsTableBody.empty();

    $transactionsLoadingState.prop('hidden', true);
    $transactionsEmptyState.prop('hidden', false);

    $transactionsEmptyState.find('strong').text(title);
    $transactionsEmptyState.find('span').text(message);
}


/* LOAD TRANSACTIONS */
function loadTransactions() {

    if (transactionsLoading) return;

    const branchCode = $('#branchCode').val();

    if (!branchCode) {
        showTransactionEmptyState(
            'Unable to load transactions',
            'Branch code is missing.');
        return;
    }

    transactionsLoading = true;

    $transactionsLoadingState.prop('hidden', false);
    $transactionsEmptyState.prop('hidden', true);
    $transactionsTableBody.empty();

    $.ajax({
        url: TRANSACTIONS_API,
        type: 'GET',

        data: {
            branchCode: branchCode,
            startDate: transactionStartPicker
                ? transactionStartPicker.input.value
                : '',
            endDate: transactionEndPicker
                ? transactionEndPicker.input.value
                : ''
        },

        dataType: 'json',

        success: function (response) {
            if (Array.isArray(response)) {
                transactions = response;
            } else if (Array.isArray(response?.data)) {
                transactions = response.data;
            } else if (Array.isArray(response?.data?.transactions)) {
                transactions = response.data.transactions;
            } else if (Array.isArray(response?.transactions)) {
                transactions = response.transactions;
            } else {
                transactions = [];
            }

            renderTransactions();
        },

        error: function (xhr, textStatus, errorThrown) {
            transactions = [];

            showTransactionEmptyState(
                'Unable to load transactions',
                `Request failed (${xhr.status}). Please try again.`
            );

            showErrorPopup('Unable to load transactions',
                `Request failed (${xhr.status}). Please try again.`);
        },

        complete: function () {
            transactionsLoading = false;
            $transactionsLoadingState.prop('hidden', true);
        }
    });
}


/* RENDER TRANSACTIONS */
function renderTransactions() {

    $transactionsTableBody.empty();

    $transactionsLoadingState.prop('hidden', true);

    if (!transactions.length) {
        $transactionsEmptyState.prop('hidden', false);
        $transactionsEmptyState.find('strong').text('No transactions found');
        $transactionsEmptyState.find('span').text('There are no transactions matching your selected date range.');

        return;
    }

    $transactionsEmptyState.prop('hidden', true);

    transactions.forEach(transaction => {

        const transactionId =
            transaction.id ??
            transaction.transactionId ??
            '';

        const orderNumber =
            transaction.orderNumber ??
            transaction.invoiceNumber ??
            transaction.transactionNo ??
            transaction.transactionNumber ??
            '-';

        const transactionDate =
            transaction.transactionDate ??
            transaction.createdAt ??
            null;

        const status = transaction.status ?? '-';

        const itemCount = getTransactionItemCount(transaction);

        const total =
            transaction.total ??
            transaction.totalAmount ??
            transaction.netAmount ??
            0;

        const row = `
            <tr class="transaction-row" data-transaction-id="${escapeTransactionHtml(transactionId)}">
                <td>${escapeTransactionHtml(orderNumber)}</td>
                <td>${escapeTransactionHtml(formatTransactionDate(transactionDate))}</td>
                <td>
                    <span class="transaction-status ${escapeTransactionHtml(getTransactionStatusClass(status))}">
                        ${escapeTransactionHtml(formatTransactionStatus(status))}
                    </span>
                </td>
                <td>${itemCount} item${itemCount === 1 ? '' : 's'}</td>
                <td>${escapeTransactionHtml(formatTransactionCurrency(total))}</td>
            </tr>
        `;

        $transactionsTableBody.append(row);
    });
}


/* TRANSACTION ROW CLICK */
$transactionsTableBody.on('click', '.transaction-row', function () {
    const transactionId = $(this).data('transaction-id');

    if (!transactionId) return;

    console.log('Selected transaction ID:', transactionId);
});


/* SHOW / HIDE TRANSACTIONS */
function showTransactionsView(show) {

    if (show) {
        hideTransactionPosElements();

        $('#ordersView').prop('hidden', true);

        $transactionsView.prop('hidden', false);
        $transactionNavButtons.removeClass('active');
        $transactionNavButtons
            .filter('[data-nav="Transactions"]')
            .addClass('active');

        initializeTransactionCalendars();
        setDefaultTransactionDate();
        loadTransactions();
    } else {
        $transactionsView.prop('hidden', true);
        restoreTransactionPosElements();
    }
}


/* SEARCH TRANSACTIONS */
$('#searchTransactions').on('click', function () {

    if (!transactionStartPicker || !transactionEndPicker) {
        return;
    }

    const startDate = transactionStartPicker.input.value;
    const endDate = transactionEndPicker.input.value;

    if (startDate && endDate && startDate > endDate) {
        showErrorPopup(
            'Invalid Date Range',
            'The start date cannot be later than the end date.'
        );

        return;
    }

    loadTransactions();
});


/* RESET TRANSACTION FILTERS */
$('#resetTransactions').on('click', function () {
    setDefaultTransactionDate();
    loadTransactions();
});

/* TRANSACTIONS NAVIGATION */
$(document).on(
    'click',
    '.nav-btn[data-nav="Transactions"]',
    function () {
        showTransactionsView(true);
    }
);


/* CLOSE TRANSACTIONS  */
$closeTransactions.on('click', function () {

    showTransactionsView(false);

    $transactionNavButtons.removeClass('active');
    $transactionNavButtons
        .filter('[data-nav="POS"]')
        .addClass('active');
});


/* NAVIGATION: POS / ORDERS */

$(document).on('click', '.nav-btn', function () {

    const selectedNav = $(this).attr('data-nav');

    if (selectedNav === 'Transactions') {
        return;
    }

    showTransactionsView(false);
});


/* ================== TRANSACTION DETAILS REFERENCES =================== */
const $transactionDetailsView = $("#transactionDetailsView");
const $closeTransactionDetails = $("#closeTransactionDetails");
const $transactionDetailsItemsBody = $("#transactionDetailsItemsBody");
const $transactionDetailsNoItems = $("#transactionDetailsNoItems");

let selectedTransaction = null;

/* TRANSACTION VALUE HELPER */
function getTransactionDetailValue(object, keys, fallback = "-") {
    for (const key of keys) {
        const value = key.split(".").reduce((current, property) => {
            return current?.[property];
        }, object);

        if (value !== undefined && value !== null && value !== "") {
            return value;
        }
    }

    return fallback;
}

/* RENDER TRANSACTION ITEMS */
function renderTransactionDetailsItems(transaction) {
    $transactionDetailsItemsBody.empty();

    const items =
        transaction?.items ??
        transaction?.transactionItems ??
        transaction?.appPosTransactionItems ??
        transaction?.appPosTransactionItemList ??
        [];

    if (Array.isArray(items) && items.length > 0) {
        $transactionDetailsNoItems.prop("hidden", true);

        items.forEach((item) => {
            const name = item.productName ?? item.name ?? "Unknown Product";
            const quantity = Number(item.quantity) || 0;
            const price = Number(item.unitPrice ?? item.price ?? 0);
            const total = Number(item.totalAmount ?? quantity * price);

            $transactionDetailsItemsBody.append(`
                <tr>
                    <td>${escapeTransactionHtml(name)}</td>
                    <td>${quantity}</td>
                    <td>${escapeTransactionHtml(formatTransactionCurrency(price))}</td>
                    <td>${escapeTransactionHtml(formatTransactionCurrency(total))}</td>
                </tr>
            `);
        });

        return;
    }

    $transactionDetailsNoItems.prop("hidden", false);
}

/* RENDER TRANSACTION DETAILS */
function renderTransactionDetails(transaction) {
    if (!transaction) return;

    selectedTransaction = transaction;

    const transactionNumber = getTransactionDetailValue(
        transaction,
        ["id", "transactionId"],
        "-",
    );

    const status = getTransactionDetailValue(
        transaction,
        ["status"],
        "COMPLETED",
    );

    const gross = Number(getTransactionDetailValue(
                transaction,
                ["grossAmount", "subtotal", "gross", "total"],
                0,),) || 0;

    const discount = Number(getTransactionDetailValue(
                transaction,
                ["discountAmount", "discount", "totalDiscount"],
                0,),) || 0;

    const vat = Number(getTransactionDetailValue(
                transaction,
                ["vatAmount", "vat", "totalVat"],
                0,),) || 0;

    const finalTotal = Number(getTransactionDetailValue(
                transaction,
                ["total", "totalAmount", "netAmount", "finalTotal"],
                gross - discount,),) || 0;

    const customer = getTransactionDetailValue(
        transaction,
        ["customerName", "customer.name", "tableName", "tableNumber"],
        "Walk-in Customer",);

    const phone = getTransactionDetailValue(
        transaction,
        ["customerPhone", "phoneNumber", "customer.phoneNumber"],
        "N/A",);

    const transactionDate = getTransactionDetailValue(
        transaction,
        ["transactionDate", "createdAt"],
        null,);

    const branch = getTransactionDetailValue(
        transaction,
        ["branchName", "branch.name", "branch.branchName"],
        "-",);

    const invoice = getTransactionDetailValue(
        transaction,
        ["invoiceNumber", "invoiceNo"],
        "-",
    );

    const paymentMethod = getTransactionDetailValue(
        transaction,
        ["paymentMethod", "payment.method"],
        "-",);

    const cashier = getTransactionDetailValue(
        transaction,
        ["cashierName", "soldBy", "cashierFullName", "user.fullName"],
        "-",);

    $("#transactionDetailsTitle").text(`Transaction #${transactionNumber}`);
    $("#transactionDetailsStatus")
        .text(formatTransactionStatus(status))
        .attr(
            "class",
            `transaction-details-status ${getTransactionStatusClass(status)}`,
        );
    $("#transactionDetailsGross").text(formatTransactionCurrency(gross));
    $("#transactionDetailsDiscount").text("-" + formatTransactionCurrency(discount),);
    $("#transactionDetailsVat").text(formatTransactionCurrency(vat));
    $("#transactionDetailsFinalTotal").text(formatTransactionCurrency(finalTotal),);
    $("#transactionDetailsCustomer").text(customer);
    $("#transactionDetailsPhone").text(phone);
    $("#transactionDetailsDate").text(transactionDate ? formatTransactionDate(transactionDate) : "-",);
    $("#transactionDetailsBranch").text(branch);
    $("#transactionDetailsInvoice").text(invoice);
    $("#transactionDetailsPaymentMethod").text(formatTransactionStatus(paymentMethod),);
    $("#transactionDetailsCashier").text(cashier);

    renderTransactionDetailsItems(transaction);

    $transactionsView.prop("hidden", true);
    $transactionDetailsView.prop("hidden", false);
}

/* TRANSACTION ROW CLICK */
$transactionsTableBody.on("click", ".transaction-row", function () {
    const transactionId = String($(this).data("transaction-id"));

    const transaction = transactions.find((item) => {
        const id = item.id ?? item.transactionId;

        return String(id) === transactionId;
    });

    if (!transaction) {
        console.error("Transaction details not found:", transactionId);
        return;
    }

    renderTransactionDetails(transaction);
});

/* CLOSE TRANSACTION DETAILS */
$closeTransactionDetails.on("click", function () {
    $transactionDetailsView.prop("hidden", true);
    $transactionsView.prop("hidden", false);
    selectedTransaction = null;
});

/* COPY INVOICE NUMBER */
$("#copyTransactionInvoice").on("click", async function () {
    if (!selectedTransaction) return;

    const invoice = $("#transactionDetailsInvoice").text();

    if (!invoice || invoice === "-") return;

    try {
        await navigator.clipboard.writeText(invoice);

        $(this).html('<i class="fa-solid fa-check"></i>');

        setTimeout(() => {
            $(this).html('<i class="fa-regular fa-copy"></i>');
        }, 1500);
    } catch (error) {
        console.error("Unable to copy invoice number:", error);
    }
});

/* ========================================
 *          VOID TRANSACTION
 *======================================== */
$("#voidTransactionBtn").on("click", function () {
    if (!selectedTransaction) return;

    const confirmed = window.confirm(
        "Are you sure you want to void this transaction?",
    );

    if (!confirmed) return;

    document.dispatchEvent(
        new CustomEvent("tteh:transaction-void", {
            detail: {
                transaction: selectedTransaction,
            },
        }),
    );

    /* Submit Void Request */
});

/* ========================================
 *          RETURN TRANSACTION
 *======================================== */
$("#returnTransactionBtn")
    .off("click")
    .on("click", function () {
        openTransactionReturnModal();
    });

$("#completeTransactionReturn").on("click", function () {
    if (!selectedTransaction) {
        return;
    }

    const reason = $transactionReturnReason.val().trim();
    const refundMethod = $transactionRefundMethod.val();
    const selectedItems = transactionReturnItems.filter(
        (item) => item.returnQuantity > 0,
    );

    if (selectedItems.length === 0) {
        showErrorPopup("Return Required","Please select at least one item quantity to return.");
        return;
    }

    if (!reason) {
        showErrorPopup("Reason Required","Please provide a reason for this return.");
        $transactionReturnReason.trigger("focus");
        return;
    }

    const refundableAmount = updateTransactionRefundableAmount();
    const returnData = {
        transactionId: selectedTransaction.id ?? selectedTransaction.transactionId,
        refundMethod: refundMethod,
        reason: reason,
        refundableAmount: refundableAmount,
        items: selectedItems.map((item) => ({
            productId: item.productId,
            productName: item.name,
            quantity: item.returnQuantity,
            unitPrice: item.unitPrice,
            totalAmount: item.returnQuantity * item.unitPrice,
            sellable: item.sellable,
        })),
    };

    /* Submit Refund Request */
    console.log("TRANSACTION RETURN REQUEST:", returnData);

    // document.dispatchEvent(
    //     new CustomEvent("tteh:transaction-return", {
    //         detail: {
    //             transaction: selectedTransaction,
    //             returnData: returnData,
    //         },
    //     }),
    // );

    closeTransactionReturnModal();
});

/* ========================================
 *          REPRINT RECEIPT
 *======================================== */
$("#reprintTransactionReceiptBtn").on("click", function () {
    if (!selectedTransaction) return;

    document.dispatchEvent(
        new CustomEvent("tteh:transaction-reprint", {
            detail: {
                transaction: selectedTransaction,
            },
        }),
    );
});

/* TRANSACTION RETURN REFERENCES */
const $transactionReturnModal = $("#transactionReturnModal");
const $transactionReturnItemsBody = $("#transactionReturnItemsBody");
const $transactionReturnReason = $("#transactionReturnReason");
const $transactionRefundMethod = $("#transactionRefundMethod");

let transactionReturnItems = [];

/* FORMAT RETURN CURRENCY */
function formatReturnCurrency(value) {
    return new Intl.NumberFormat("en-PH", {
        style: "currency",
        currency: "PHP",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(Number(value) || 0);
}

/* OPEN RETURN MODAL */
function openTransactionReturnModal() {
    if (!selectedTransaction) {
        return;
    }

    const items = selectedTransaction.items || selectedTransaction.transactionItems || [];

    if (!Array.isArray(items) || items.length === 0) {
        showErrorPopup(
            "Unable to Process Return",
            "No transaction items were found.",
        );

        return;
    }

    transactionReturnItems = items.map((item, index) => {
        const quantity = Number(item.quantity) || 0;
        const refundedQuantity = Number(item.returnedQuantity ?? item.refundedQuantity ?? 0);
        const remainingQuantity = Math.max(0, quantity - refundedQuantity);

        return {
            index: index,
            productId: item.productId ?? item.id ?? null,
            name: item.productName ?? item.name ?? "Unknown Product",
            quantity: quantity,
            refundedQuantity: refundedQuantity,
            remainingQuantity: remainingQuantity,
            returnQuantity: 0,
            unitPrice: Number(item.unitPrice ?? item.price ?? item.sellingPrice ?? 0),
            sellable: true,
        };
    });

    $transactionReturnReason.val("");
    $transactionRefundMethod.val("CASH");

    renderTransactionReturnItems();
    updateTransactionRefundableAmount();

    $transactionReturnModal.prop("hidden", false);
}

/* RENDER RETURN ITEMS */
function renderTransactionReturnItems() {
    $transactionReturnItemsBody.empty();

    transactionReturnItems.forEach((item, index) => {
        const row = `
            <div class="transaction-return-item" data-index="${index}">
                <div class="transaction-return-item-info">
                    <strong class="transaction-return-item-name">
                        ${escapeTransactionHtml(item.name)}
                    </strong>

                    <span class="transaction-return-item-quantity">
                        ${item.refundedQuantity} refunded ·
                        ${item.remainingQuantity} remaining
                    </span>
                </div>

                <div class="transaction-return-quantity">
                    <button type="button" class="transaction-return-decrease" data-index="${index}" ${item.returnQuantity <= 0 ? "disabled" : ""}>
                        <i class="fa-solid fa-minus"></i>
                    </button>

                    <strong>${item.returnQuantity}</strong>

                    <button type="button" class="transaction-return-increase" data-index="${index}"
                            ${item.returnQuantity >= item.remainingQuantity ? "disabled" : ""}>
                        <i class="fa-solid fa-plus"></i>
                    </button>
                </div>

                <div class="transaction-return-sellable">
                    <button type="button"
                            class="transaction-return-sellable-btn ${item.sellable ? "active sellable-yes" : ""}"
                            data-index="${index}"
                            data-value="true">
    
                        <i class="fa-solid fa-check"></i>
                        Yes
                    </button>
    
                    <button type="button"
                            class="transaction-return-sellable-btn ${!item.sellable ? "active sellable-no" : ""}"
                            data-index="${index}"
                            data-value="false">
    
                        <i class="fa-solid fa-xmark"></i>
                        No
                    </button>
                </div>
            </div>
        `;

        $transactionReturnItemsBody.append(row);
    });
}

/* UPDATE REFUNDABLE AMOUNT */
function updateTransactionRefundableAmount() {
    const refundableAmount = transactionReturnItems.reduce((total, item) => {
        return total + item.returnQuantity * item.unitPrice;
    }, 0);

    $("#transactionRefundableAmount").text(
        formatReturnCurrency(refundableAmount),
    );

    return refundableAmount;
}

/* INCREASE RETURN QUANTITY */
$transactionReturnItemsBody.on(
    "click",
    ".transaction-return-increase",
    function () {
        const index = Number($(this).data("index"));
        const item = transactionReturnItems[index];

        if (!item || item.returnQuantity >= item.remainingQuantity) {
            return;
        }

        item.returnQuantity++;

        renderTransactionReturnItems();
        updateTransactionRefundableAmount();
    },
);

/* DECREASE RETURN QUANTITY */
$transactionReturnItemsBody.on(
    "click",
    ".transaction-return-decrease",
    function () {
        const index = Number($(this).data("index"));
        const item = transactionReturnItems[index];

        if (!item || item.returnQuantity <= 0) {
            return;
        }

        item.returnQuantity--;

        renderTransactionReturnItems();
        updateTransactionRefundableAmount();
    },
);

/* SELLABLE SELECTION */
$transactionReturnItemsBody.on(
    "click",
    ".transaction-return-sellable-btn",
    function () {
        const index = Number($(this).data("index"));
        const item = transactionReturnItems[index];

        if (!item) {
            return;
        }

        item.sellable = $(this).data("value") === true || $(this).data("value") === "true";
        renderTransactionReturnItems();
    },
);

/* CLOSE RETURN MODAL */
function closeTransactionReturnModal() {
    $transactionReturnModal.prop("hidden", true);
}

$("#closeTransactionReturn, #transactionReturnBackdrop").on(
    "click",
    closeTransactionReturnModal,
);
