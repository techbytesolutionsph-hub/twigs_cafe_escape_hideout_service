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


/* ========================================
*      POS ELEMENT DISPLAY REFERENCES
*======================================== */

const transactionPosElements = [
    $('.category-panel'),
    $('.products-area'),
    $('.cart-panel')
];

let transactionOriginalDisplays = [];


/* ========================================
*                 HELPERS
*======================================== */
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


/* ========================================
*            HIDE POS ELEMENTS
*======================================== */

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


/* ========================================
*          RESTORE POS ELEMENTS
*======================================== */
function restoreTransactionPosElements() {

    transactionOriginalDisplays.forEach(item => {
        item.element.style.display = item.display;
    });

    transactionOriginalDisplays = [];
}

/* ========================================
*  TRANSACTIONS CUSTOM CALENDAR
*======================================== */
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


/* ========================================
*  DEFAULT TRANSACTION DATE
*======================================== */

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


/* ========================================
*         TRANSACTION EMPTY STATE
*======================================== */
function showTransactionEmptyState(title, message) {

    $transactionsTableBody.empty();

    $transactionsLoadingState.prop('hidden', true);
    $transactionsEmptyState.prop('hidden', false);

    $transactionsEmptyState.find('strong').text(title);
    $transactionsEmptyState.find('span').text(message);
}


/* ========================================
*            LOAD TRANSACTIONS
*======================================== */
function loadTransactions() {

    if (transactionsLoading) return;

    const branchCode = $('#branchCode').val();

    if (!branchCode) {
        showTransactionEmptyState(
            'Unable to load transactions',
            'Branch code is missing.'
        );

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
            console.log('TRANSACTIONS RESPONSE:', response);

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


/* ========================================
*          RENDER TRANSACTIONS
*======================================== */

function renderTransactions() {

    $transactionsTableBody.empty();

    $transactionsLoadingState.prop('hidden', true);

    if (!transactions.length) {

        $transactionsEmptyState.prop('hidden', false);

        $transactionsEmptyState.find('strong').text('No transactions found');
        $transactionsEmptyState.find('span').text(
            'There are no transactions matching your selected date range.'
        );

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
            <tr class="transaction-row"
                data-transaction-id="${escapeTransactionHtml(transactionId)}">

                <td>${escapeTransactionHtml(orderNumber)}</td>

                <td>${escapeTransactionHtml(
            formatTransactionDate(transactionDate)
        )}</td>

                <td>
                    <span class="transaction-status ${escapeTransactionHtml(
            getTransactionStatusClass(status)
        )}">
                        ${escapeTransactionHtml(
            formatTransactionStatus(status)
        )}
                    </span>
                </td>

                <td>${itemCount} item${itemCount === 1 ? '' : 's'}</td>

                <td>${escapeTransactionHtml(
            formatTransactionCurrency(total)
        )}</td>

            </tr>
        `;

        $transactionsTableBody.append(row);
    });
}


/* ========================================
*         TRANSACTION ROW CLICK
*======================================== */

$transactionsTableBody.on('click', '.transaction-row', function () {

    const transactionId = $(this).data('transaction-id');

    if (!transactionId) return;

    console.log('Selected transaction ID:', transactionId);
});


/* ========================================
*        SHOW / HIDE TRANSACTIONS
*======================================== */

function showTransactionsView(show) {

    if (show) {

        // Hide POS elements.
        hideTransactionPosElements();

        // Hide Orders.
        $('#ordersView').prop('hidden', true);

        // Show Transactions.
        $transactionsView.prop('hidden', false);

        // Update navigation.
        $transactionNavButtons.removeClass('active');

        $transactionNavButtons
            .filter('[data-nav="Transactions"]')
            .addClass('active');

        // Initialize calendars.
        initializeTransactionCalendars();

        // Set default date range to today.
        setDefaultTransactionDate();

        // Retrieve transactions.
        loadTransactions();

    } else {

        // Hide Transactions.
        $transactionsView.prop('hidden', true);

        // Restore POS elements.
        restoreTransactionPosElements();
    }
}


/* ========================================
*         SEARCH TRANSACTIONS
*======================================== */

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


/* ========================================
*      RESET TRANSACTION FILTERS
*======================================== */

$('#resetTransactions').on('click', function () {

    setDefaultTransactionDate();

    loadTransactions();
});


/* ========================================
*         TRANSACTIONS NAVIGATION
*======================================== */

$(document).on(
    'click',
    '.nav-btn[data-nav="Transactions"]',
    function () {

        showTransactionsView(true);
    }
);


/* ========================================
*           CLOSE TRANSACTIONS
*======================================== */

$closeTransactions.on('click', function () {

    showTransactionsView(false);

    $transactionNavButtons.removeClass('active');

    $transactionNavButtons
        .filter('[data-nav="POS"]')
        .addClass('active');
});


/* ========================================
*       NAVIGATION: POS / ORDERS
*======================================== */

$(document).on('click', '.nav-btn', function () {

    const selectedNav = $(this).attr('data-nav');

    // Transactions has its own navigation handler.
    if (selectedNav === 'Transactions') {
        return;
    }

    // Close Transactions when navigating elsewhere.
    showTransactionsView(false);
});