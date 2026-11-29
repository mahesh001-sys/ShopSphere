
import { useCallback, useEffect, useMemo, useState } from 'react'

import api from '../../services/api'
import './AdminOrders.css'

const ORDER_STATUSES = [
  'PLACED',
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'CANCELLED',
]

const NEXT_STATUSES = {
  PLACED: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['PROCESSING', 'CANCELLED'],
  PROCESSING: ['SHIPPED'],
  SHIPPED: ['OUT_FOR_DELIVERY'],
  OUT_FOR_DELIVERY: ['DELIVERED'],
  DELIVERED: [],
  CANCELLED: [],
}

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

const dateFormatter = new Intl.DateTimeFormat('en-IN', {
  dateStyle: 'medium',
  timeStyle: 'short',
})

function formatStatus(status = '') {
  return status
    .toLowerCase()
    .split('_')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ')
}

function formatDate(value) {
  if (!value) return 'Not available'

  const date = new Date(value)

  return Number.isNaN(date.getTime())
    ? 'Not available'
    : dateFormatter.format(date)
}

function getShippingAddress(order) {
  return [
    order.shippingAddress,
    order.shippingCity,
    order.shippingState,
    order.shippingCountry,
    order.shippingPostalCode,
  ]
    .filter(Boolean)
    .join(', ')
}

function AdminOrders() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [expandedOrder, setExpandedOrder] = useState(null)
  const [selectedStatuses, setSelectedStatuses] = useState({})
  const [updatingOrder, setUpdatingOrder] = useState(null)

  const loadOrders = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/admin/orders')

      setOrders(Array.isArray(response?.data) ? response.data : [])
    } catch (err) {
      setError(err.message || 'Unable to load orders.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let isActive = true

    const fetchOrders = async () => {
      try {
        const response = await api.get('/admin/orders')

        if (isActive) {
          setOrders(Array.isArray(response?.data) ? response.data : [])
        }
      } catch (err) {
        if (isActive) {
          setError(err.message || 'Unable to load orders.')
        }
      } finally {
        if (isActive) {
          setLoading(false)
        }
      }
    }

    fetchOrders()

    return () => {
      isActive = false
    }
  }, [])

  const filteredOrders = useMemo(() => {
    const query = searchTerm.trim().toLowerCase()

    return orders.filter((order) => {
      const matchesStatus =
        statusFilter === 'ALL' || order.status === statusFilter

      const matchesSearch =
        !query ||
        order.orderNumber?.toLowerCase().includes(query) ||
        String(order.userId ?? '').includes(query) ||
        order.items?.some((item) =>
          item.productName?.toLowerCase().includes(query),
        )

      return matchesStatus && matchesSearch
    })
  }, [orders, searchTerm, statusFilter])

  const stats = useMemo(
    () => ({
      total: orders.length,
      placed: orders.filter((order) => order.status === 'PLACED').length,
      processing: orders.filter(
        (order) => order.status === 'PROCESSING',
      ).length,
      delivered: orders.filter(
        (order) => order.status === 'DELIVERED',
      ).length,
      cancelled: orders.filter(
        (order) => order.status === 'CANCELLED',
      ).length,
    }),
    [orders],
  )

  const handleStatusSelection = (orderNumber, status) => {
    setSelectedStatuses((previous) => ({
      ...previous,
      [orderNumber]: status,
    }))
  }

  const handleStatusUpdate = async (order) => {
    const newStatus = selectedStatuses[order.orderNumber]

    if (!newStatus || !NEXT_STATUSES[order.status]?.includes(newStatus)) {
      setError('Please select a valid next order status.')
      return
    }

    if (
      newStatus === 'CANCELLED' &&
      !window.confirm(
        `Cancel order ${order.orderNumber}? Product stock will be restored and pending payment will be marked failed.`,
      )
    ) {
      return
    }

    setUpdatingOrder(order.orderNumber)
    setError('')
    setSuccess('')

    try {
      const response = await api.put(
        `/admin/orders/${encodeURIComponent(order.orderNumber)}/status`,
        { status: newStatus },
      )

      if (!response?.data) {
        throw new Error('The server did not return the updated order.')
      }

      setOrders((previous) =>
        previous.map((item) =>
          item.orderNumber === order.orderNumber
            ? response.data
            : item,
        ),
      )

      setSelectedStatuses((previous) => ({
        ...previous,
        [order.orderNumber]: '',
      }))

      setSuccess(
        `Order ${order.orderNumber} updated to ${formatStatus(newStatus)}.`,
      )
    } catch (err) {
      setError(err.message || 'Unable to update order status.')
    } finally {
      setUpdatingOrder(null)
    }
  }

  const toggleOrderDetails = (orderNumber) => {
    setExpandedOrder((previous) =>
      previous === orderNumber ? null : orderNumber,
    )
  }

  return (
    <main className="admin-orders-page">
      <div className="page-container section-padding">
        <div className="admin-orders-header">
          <div>
            <span className="admin-orders-eyebrow">STORE MANAGEMENT</span>
            <h1>Order Management</h1>
            <p>
              Review customer orders, track payments and manage order
              fulfillment.
            </p>
          </div>

          <button
            type="button"
            className="admin-orders-refresh"
            onClick={loadOrders}
            disabled={loading}
          >
            <span aria-hidden="true">↻</span>
            {loading ? 'Refreshing...' : 'Refresh Orders'}
          </button>
        </div>

        {error && (
          <div className="admin-orders-alert error" role="alert">
            {error}
          </div>
        )}

        {success && (
          <div className="admin-orders-alert success" role="status">
            {success}
          </div>
        )}

        <section className="admin-orders-stats">
          <article className="admin-order-stat">
            <span>Total Orders</span>
            <strong>{stats.total}</strong>
            <small>All customer orders</small>
          </article>

          <article className="admin-order-stat">
            <span>New Orders</span>
            <strong>{stats.placed}</strong>
            <small>Awaiting confirmation</small>
          </article>

          <article className="admin-order-stat">
            <span>Processing</span>
            <strong>{stats.processing}</strong>
            <small>Being prepared</small>
          </article>

          <article className="admin-order-stat">
            <span>Delivered</span>
            <strong>{stats.delivered}</strong>
            <small>Successfully delivered</small>
          </article>

          <article className="admin-order-stat">
            <span>Cancelled</span>
            <strong>{stats.cancelled}</strong>
            <small>Cancelled orders</small>
          </article>
        </section>

        <section className="admin-orders-content">
          <div className="admin-orders-toolbar">
            <div>
              <h2>All Orders</h2>
              <p>Search and manage orders in your store.</p>
            </div>

            <div className="admin-orders-filters">
              <input
                type="search"
                placeholder="Search order, user ID or product..."
                value={searchTerm}
                onChange={(event) => setSearchTerm(event.target.value)}
                aria-label="Search orders"
              />

              <select
                value={statusFilter}
                onChange={(event) => setStatusFilter(event.target.value)}
                aria-label="Filter orders by status"
              >
                <option value="ALL">All Statuses</option>
                {ORDER_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {formatStatus(status)}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {loading ? (
            <div className="admin-orders-message">
              <div className="loading-spinner" />
              <p>Loading orders...</p>
            </div>
          ) : filteredOrders.length === 0 ? (
            <div className="admin-orders-message">
              <span className="admin-orders-empty-icon" aria-hidden="true">
                📦
              </span>
              <h3>
                {orders.length === 0
                  ? 'No orders yet'
                  : 'No matching orders'}
              </h3>
              <p>
                {orders.length === 0
                  ? 'Customer orders will appear here.'
                  : 'Try changing your search or status filter.'}
              </p>
            </div>
          ) : (
            <div className="admin-orders-list">
              {filteredOrders.map((order) => {
                const availableStatuses = NEXT_STATUSES[order.status] || []
                const isExpanded =
                  expandedOrder === order.orderNumber
                const isUpdating =
                  updatingOrder === order.orderNumber

                return (
                  <article
                    className="admin-order-card"
                    key={order.orderNumber}
                  >
                    <div className="admin-order-main">
                      <div className="admin-order-identity">
                        <span className="admin-order-label">
                          ORDER NUMBER
                        </span>
                        <strong>{order.orderNumber}</strong>
                        <small>{formatDate(order.createdAt)}</small>
                      </div>

                      <div className="admin-order-customer">
                        <span className="admin-order-label">USER ID</span>
                        <strong>#{order.userId}</strong>
                        <small>
                          {order.totalItems ?? 0} items
                        </small>
                      </div>

                      <div className="admin-order-total">
                        <span className="admin-order-label">
                          ORDER TOTAL
                        </span>
                        <strong>
                          {currencyFormatter.format(
                            Number(order.totalAmount || 0),
                          )}
                        </strong>
                        <small>{order.paymentMethod || 'Not specified'}</small>
                      </div>

                      <div className="admin-order-status">
                        <span
                          className={`admin-order-badge status-${String(
                            order.status,
                          ).toLowerCase()}`}
                        >
                          {formatStatus(order.status)}
                        </span>
                        <small>
                          Payment: {formatStatus(order.paymentStatus || 'UNKNOWN')}
                        </small>
                      </div>

                      <button
                        type="button"
                        className="admin-order-details-button"
                        onClick={() =>
                          toggleOrderDetails(order.orderNumber)
                        }
                        aria-expanded={isExpanded}
                      >
                        {isExpanded ? 'Hide Details' : 'View Details'}
                      </button>
                    </div>

                    {isExpanded && (
                      <div className="admin-order-expanded">
                        <div className="admin-order-detail-grid">
                          <section>
                            <h3>Shipping Information</h3>
                            <p>{getShippingAddress(order) || 'Not available'}</p>
                          </section>

                          <section>
                            <h3>Payment Information</h3>
                            <p>
                              <strong>Method:</strong>{' '}
                              {order.paymentMethod || 'Not available'}
                            </p>
                            <p>
                              <strong>Status:</strong>{' '}
                              {formatStatus(order.paymentStatus || 'UNKNOWN')}
                            </p>
                          </section>
                        </div>

                        <section className="admin-order-items-section">
                          <h3>Ordered Products</h3>

                          {order.items?.length ? (
                            <div className="admin-order-items">
                              {order.items.map((item) => (
                                <div
                                  className="admin-order-item"
                                  key={item.itemId}
                                >
                                  {item.imageUrl ? (
                                    <img
                                      src={item.imageUrl}
                                      alt={item.productName}
                                    />
                                  ) : (
                                    <div className="admin-order-item-placeholder">
                                      📦
                                    </div>
                                  )}

                                  <div className="admin-order-item-info">
                                    <strong>{item.productName}</strong>
                                    <small>Product ID: {item.productId}</small>
                                    <small>
                                      {item.quantity} ×{' '}
                                      {currencyFormatter.format(
                                        Number(item.unitPrice || 0),
                                      )}
                                    </small>
                                  </div>

                                  <strong className="admin-order-item-subtotal">
                                    {currencyFormatter.format(
                                      Number(item.subtotal || 0),
                                    )}
                                  </strong>
                                </div>
                              ))}
                            </div>
                          ) : (
                            <p>No product details available.</p>
                          )}
                        </section>

                        <div className="admin-order-update">
                          <div>
                            <h3>Update Order Status</h3>
                            {availableStatuses.length > 0 ? (
                              <p>
                                Select one of the permitted next statuses.
                              </p>
                            ) : (
                              <p>
                                This order has reached a final status.
                              </p>
                            )}
                          </div>

                          {availableStatuses.length > 0 && (
                            <div className="admin-order-update-controls">
                              <select
                                value={
                                  selectedStatuses[order.orderNumber] || ''
                                }
                                onChange={(event) =>
                                  handleStatusSelection(
                                    order.orderNumber,
                                    event.target.value,
                                  )
                                }
                                disabled={isUpdating}
                                aria-label={`Next status for ${order.orderNumber}`}
                              >
                                <option value="">Select new status</option>
                                {availableStatuses.map((status) => (
                                  <option key={status} value={status}>
                                    {formatStatus(status)}
                                  </option>
                                ))}
                              </select>

                              <button
                                type="button"
                                onClick={() => handleStatusUpdate(order)}
                                disabled={
                                  isUpdating ||
                                  !selectedStatuses[order.orderNumber]
                                }
                              >
                                {isUpdating ? 'Updating...' : 'Update Status'}
                              </button>
                            </div>
                          )}
                        </div>
                      </div>
                    )}
                  </article>
                )
              })}
            </div>
          )}

          {!loading && filteredOrders.length > 0 && (
            <div className="admin-orders-footer">
              Showing {filteredOrders.length} of {orders.length} orders
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default AdminOrders
