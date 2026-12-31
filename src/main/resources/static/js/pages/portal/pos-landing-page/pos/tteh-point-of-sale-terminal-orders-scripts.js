/* =========== ORDERS VIEW ========== */
const $ordersView = $('#ordersView');
const $closeOrders = $('#closeOrders');
const $orderSearch = $('#orderSearch');
const $orderStatusFilter = $('#orderStatusFilter');
const $resetOrders = $('#resetOrders');
const $ordersTableBody = $('#ordersTableBody');
const $ordersEmptyState = $('#ordersEmptyState');
const $navButtons = $('.nav-btn');
const $mainContent = $('main');

let orders = [];
let ordersLoading = false;

/* =========== POS PENDING ORDER REFERENCE ========== */
window.currentOrderId = null;
window.currentOrderNo = null;

/* =========== API CONFIGURATION ========== */
const ORDERS_API = '/api/v1/pos/get-orders';

/* =========== HELPERS ========== */
function escapeOrderHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, char => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[char]);
}

function formatOrderCurrency(value) {
    return new Intl.NumberFormat('en-PH', {
        style: 'currency',
        currency: 'PHP',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(Number(value) || 0);
}

function formatOrderDate(value) {
    if (!value) return '-';

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) return '-';

    return date.toLocaleString('en-PH', {
        month: 'short',
        day: 'numeric',
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    });
}

function formatOrderStatus(status) {
    return String(status || 'PENDING')
        .toLowerCase()
        .replace(/_/g, ' ')
        .replace(/\b\w/g, char => char.toUpperCase());
}

function getOrderStatusClass(status) {
    return String(status || 'PENDING').toLowerCase();
}

function showOrdersMessage(message) {
    console.log(message);
}

/* =========== SHOW / HIDE ORDERS ========== */
function showOrdersView(show) {
    $ordersView.prop('hidden', !show);
    $mainContent.toggleClass('show-orders', show);

    $navButtons.removeClass('active')
        .filter(`[data-nav="${show ? 'Orders' : 'POS'}"]`)
        .addClass('active');

    if (show) {
        loadOrders();
    }
}

$(document).on("click", ".order-cancel-btn", function () {

    const orderId = $(this).data("order-id");
    const branchCode = $("#branchCode").val();
    const $button = $(this);

    if ($(this).prop("disabled")) {
        return;
    }

    if (!orderId) {
        showErrorPopup("Error", "Invalid order ID.");
        return;
    }

    showConfirmPopup(
        "Cancel Order?",
        "Are you sure you want to cancel this order?",
        function () {

            $button.prop("disabled", true);

            $.ajax({
                url: `/api/v1/pos/cancel-order/${encodeURIComponent(orderId)}`,
                type: "PUT",
                data: {
                    branchCode: branchCode
                },
                success: function () {
                    showSuccessPopup("Success", "Order cancelled successfully.");
                    loadOrders();
                },
                error: function (xhr) {
                    console.error("Cancel order failed:", xhr);

                    showErrorPopup(
                        "Error",
                        xhr.responseJSON?.message || "Unable to cancel order."
                    );
                },
                complete: function () {
                    $button.prop("disabled", false);
                }
            });

        }
    );
});

/* =========== BOTTOM NAVIGATION ========== */
$navButtons.on('click', function () {

    const nav = $(this).data('nav');

    if (nav === 'Orders') {
        showOrdersView(true);
        return;
    }

    $ordersView.prop('hidden', true);
    $mainContent.removeClass('show-orders');

    $navButtons.removeClass('active');
    $(this).addClass('active');
});

/* =========== CLOSE ORDERS ========== */
$closeOrders.on('click', function () {
    showOrdersView(false);
});

/* =========== GET ORDERS ========== */
function loadOrders() {
    if (ordersLoading) return;

    ordersLoading = true;

    const selectedStatus = $orderStatusFilter.val() || 'PENDING';

    $ordersEmptyState.prop('hidden', true);
    $ordersTableBody.html(`
        <tr>
            <td colspan="7" style="text-align:center;padding:40px;">
                <i class="fa-solid fa-spinner fa-spin"></i>
                Loading orders...
            </td>
        </tr>
    `);

    $.ajax({
        url: ORDERS_API,
        type: 'GET',
        data: {
            branchCode: $('#branchCode').val(),
            status: selectedStatus
        },
        dataType: 'json',
        success: function (response) {
            if (!Array.isArray(response)) {
                orders = [];
                renderOrders();
                showOrdersMessage('Unable to retrieve orders.');
                return;
            }

            orders = response;
            renderOrders();
        },

        error: function (xhr) {
            orders = [];
            renderOrders();

            showOrdersMessage(
                xhr.responseJSON?.message || 'Failed to load orders.'
            );
        },

        complete: function () {
            ordersLoading = false;
        }
    });
}

/* =========== RENDER ORDERS ========== */
function renderOrders() {
    const searchValue = $orderSearch.val().trim().toLowerCase();
    const filteredOrders = orders.filter(order => {

        const searchText = [
            order.orderNo,
            order.customerName,
            order.customerContact,
            order.tableNumber,
            ...(order.items || []).map(item => item.name),
            ...(order.items || []).map(item => item.variantName)
        ].join(' ').toLowerCase();

        return searchText.includes(searchValue);
    });

    if (!filteredOrders.length) {
        $ordersTableBody.empty();
        $ordersEmptyState.prop('hidden', false);
        return;
    }

    $ordersEmptyState.prop('hidden', true);

    const html = filteredOrders.map(order => {
        const orderId = order.id ?? order.orderId;
        const items = order.items || [];
        const itemCount = Number(order.itemCount ?? items.length);

        const orderStatus = String(order.status).trim().toUpperCase();
        const disableCancel = ['CANCELLED', 'COMPLETED'].includes(orderStatus);

        const detailsHtml = items.map(item => {
            const quantity = Number(item.quantity) || 0;
            const unitPrice = Number(item.unitPrice) || 0;
            const total = Number(item.total ?? quantity * unitPrice);
            const itemName = escapeOrderHtml(item.name);
            const variantName = escapeOrderHtml(item.variantName);

            return `
                <tr>
                    <td>
                        ${itemName}
                        ${variantName
                ? `<small> (${variantName})</small>`
                : ''}
                    </td>
                    <td>${quantity}</td>
                    <td>${formatOrderCurrency(unitPrice)}</td>
                    <td>${formatOrderCurrency(total)}</td>
                </tr>
            `;
        }).join('');

        const statusClass = getOrderStatusClass(order.status);

        return `
            <tr class="order-row" data-order-id="${escapeOrderHtml(orderId)}" data-status="${escapeOrderHtml(order.status)}">
                <td>
                    <strong>#${escapeOrderHtml(order.orderNo)}</strong>
                </td>
                <td>
                    ${escapeOrderHtml(formatOrderDate(order.createdAt))}
                </td>
                <td>
                    ${escapeOrderHtml(order.tableNumber || order.customerName || '-')}
                </td>
                <td>
                    <span class="order-status ${statusClass}">
                        ${escapeOrderHtml(formatOrderStatus(order.status))}
                    </span>
                </td>
                <td>
                    <button type="button"
                            class="order-items-toggle"
                            aria-expanded="false">
                        ${itemCount} item${itemCount === 1 ? '' : 's'}
                        <i class="fa-solid fa-chevron-down"></i>
                    </button>
                </td>
                <td class="order-total">
                    ${formatOrderCurrency(order.total)}
                </td>
                <td>
                    <button type="button" class="order-cancel-btn" data-order-id="${escapeOrderHtml(orderId)}" ${disableCancel ? 'disabled' : ''}>
                        Cancel
                    </button>
                </td>
            </tr>

            <tr class="order-items-row" hidden>
                <td colspan="7">
                    <div class="order-items-details">
                        <table class="order-items-table">
                            <thead>
                                <tr>
                                    <th>NAME</th>
                                    <th>QTY</th>
                                    <th>PRICE</th>
                                    <th>TOTAL</th>
                                </tr>
                            </thead>

                            <tbody>
                                ${detailsHtml}
                            </tbody>
                        </table>
                    </div>
                </td>
            </tr>
        `;
    }).join('');

    $ordersTableBody.html(html);
}

/* =========== SEARCH ========== */
$orderSearch.on('input', function () {
    renderOrders();
});

/* =========== STATUS FILTER ========== */
$orderStatusFilter.on('change', function () {
    loadOrders();
});

/* =========== RESET FILTERS ========== */
$resetOrders.on('click', function () {
    $orderSearch.val('');
    $orderStatusFilter.val('PENDING');

    loadOrders();
});

/* =========== EXPAND / COLLAPSE ORDER ITEMS ========== */
$ordersTableBody.on(
    'click',
    '.order-items-toggle',
    function (event) {

        event.stopPropagation();

        const $toggle = $(this);
        const $row = $toggle.closest('.order-row');
        const $detailsRow = $row.next('.order-items-row');

        if (!$detailsRow.length) return;

        const expanded = $toggle.attr('aria-expanded') === 'true';

        $detailsRow.prop('hidden', expanded);
        $toggle.toggleClass('expanded', !expanded)
            .attr('aria-expanded', String(!expanded));
    }
);

/* =========== SELECT ORDER / LOAD INTO POS ========== */
$ordersTableBody.on('click', '.order-row', function (event) {

    if ($(event.target).closest('button').length) return;

    const orderId = $(this).data('order-id');

    if (!orderId) return;

    loadPendingOrder(orderId);
});

/* =========== GET PENDING ORDER DETAILS ========== */

function loadPendingOrder(orderId) {

    $.ajax({
        url: `${ORDERS_API}/${encodeURIComponent(orderId)}`,
        type: 'GET',
        data: {
            branchCode: $("#branchCode").val()
        },
        dataType: 'json',
        success: function(response) {
            const order = response?.data?.order ||
                response?.data ||
                response;

            const orderStatus = String(order.status || '').trim().toUpperCase();

            if (orderStatus !== 'PENDING') {
                showErrorPopup("Unable to Load", "Only pending orders can be loaded.");
                return;
            }

            if (!order || !Array.isArray(order.items)) {
                console.error("INVALID ORDER RESPONSE:", response);
                showOrdersMessage('Invalid order details received.');
                return;
            }

            if (String(order.status).toUpperCase() !== 'PENDING') {
                showOrdersMessage('Only pending orders can be loaded into POS.');
                return;
            }

            /* RESTORE EXISTING ORDER REFERENCE */
            window.currentOrderId = order.id ?? order.orderId;
            window.currentOrderNo = order.orderNo;

            /* LOAD ITEMS INTO EXISTING POS CART */
            if (typeof window.loadOrderIntoPos !== 'function' || !window.loadOrderIntoPos(order)) {
                showOrdersMessage('Unable to load order items into POS.');
                return;
            }

            /* CLOSE ORDERS VIEW */
            showOrdersView(false);
            showOrdersMessage(`Order #${order.orderNo} loaded successfully.`);
        },

        error: function(xhr, status, error) {
            showErrorPopup("Error", "Failed to load pending order.");
        }
    });
}