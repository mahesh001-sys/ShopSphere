
import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import { useAuth } from '../../context/useAuth'
import api from '../../services/api'

import './Orders.css'

const formatCurrency = (amount) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  }).format(Number(amount ?? 0))

const formatDate = (value) => {
  if (!value) return 'Date unavailable'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return 'Date unavailable'

  return new Intl.DateTimeFormat('en-IN', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date)
}

const formatStatus = (status) =>
  String(status ?? 'UNKNOWN')
    .replaceAll('_', ' ')
    .toLowerCase()
    .replace(/\b\w/g, (character) => character.toUpperCase())

const canCancelOrder = (status) =>
  status === 'PLACED' || status === 'CONFIRMED'

function Orders() {
  const { isAuthenticated } = useAuth()

  const [orders, setOrders] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [expandedOrder, setExpandedOrder] = useState(null)
  const [processingOrder, setProcessingOrder] = useState(null)

  const loadOrders = useCallback(async () => {
    setIsLoading(true)
    setError('')

    try {
      const response = await api.get('/orders')
      setOrders(Array.isArray(response.data) ? response.data : [])
    } catch (err) {
      setError(err.message || 'Unable to load your orders.')
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    if (!isAuthenticated) return

    let isActive = true

    api.get('/orders')
      .then((response) => {
        if (isActive) {
          setOrders(Array.isArray(response.data) ? response.data : [])
        }
      })
      .catch((err) => {
        if (isActive) {
          setError(err.message || 'Unable to load your orders.')
        }
      })
      .finally(() => {
        if (isActive) {
          setIsLoading(false)
        }
      })

    return () => {
      isActive = false
    }
  }, [isAuthenticated])

  const handleRetry = () => {
    loadOrders()
  }

  const handleCancelOrder = async (order) => {
    if (processingOrder) return

    const confirmed = window.confirm(
      `Are you sure you want to cancel order ${order.orderNumber}?`,
    )

    if (!confirmed) return

    setProcessingOrder(order.orderNumber)
    setError('')
    setMessage('')

    try {
      const response = await api.put(
        `/orders/${encodeURIComponent(order.orderNumber)}/cancel`,
      )

      const updatedOrder = response.data

      if (!updatedOrder?.orderNumber) {
        throw new Error('The server returned an invalid order response.')
      }

      setOrders((currentOrders) =>
        currentOrders.map((item) =>
          item.orderNumber === updatedOrder.orderNumber
            ? updatedOrder
            : item,
        ),
      )

      setMessage(
        `Order ${order.orderNumber} has been cancelled successfully.`,
      )
    } catch (err) {
      setError(err.message || 'Unable to cancel this order.')
    } finally {
      setProcessingOrder(null)
    }
  }

  const toggleOrderDetails = (orderNumber) => {
    setExpandedOrder((current) =>
      current === orderNumber ? null : orderNumber,
    )
  }

  if (!isAuthenticated) {
    return (
      <main className="orders-page page-container section-padding">
        <div className="orders-empty-state">
          <div className="orders-empty-icon">🔐</div>
          <h2>Sign in to view your orders</h2>
          <p>Please log in to access your order history.</p>

          <Link to="/login" className="orders-primary-button">
            Sign In
          </Link>
        </div>
      </main>
    )
  }

  return (
    <main className="orders-page page-container section-padding">
      <section className="orders-header">
        <div>
          <span className="orders-eyebrow">YOUR SHOPPING SPACE</span>
          <h1>My Orders</h1>
          <p>View and manage all your ShopSphere purchases.</p>
        </div>

        <Link to="/products" className="orders-shop-button">
          Continue Shopping
        </Link>
      </section>

      {message && (
        <div className="orders-alert orders-alert-success" role="status">
          <span>✓</span>
          {message}
        </div>
      )}

      {error && (
        <div className="orders-alert orders-alert-error" role="alert">
          <span>{error}</span>
          <button type="button" onClick={handleRetry}>
            Retry
          </button>
        </div>
      )}

      {isLoading ? (
        <div className="orders-loading" role="status">
          <div className="orders-spinner" />
          <p>Loading your orders...</p>
        </div>
      ) : orders.length === 0 ? (
        <div className="orders-empty-state">
          <div className="orders-empty-icon">📦</div>
          <h2>No orders yet</h2>
          <p>
            You haven't placed any orders yet. Explore our products
            and find something you love.
          </p>

          <Link to="/products" className="orders-primary-button">
            Explore Products
          </Link>
        </div>
      ) : (
        <>
          <div className="orders-summary">
            <div>
              <span className="orders-summary-label">Total Orders</span>
              <strong>{orders.length}</strong>
            </div>

            <div>
              <span className="orders-summary-label">
                Total Order Value
              </span>
              <strong>
                {formatCurrency(
                  orders.reduce(
                    (total, order) =>
                      total + Number(order.totalAmount ?? 0),
                    0,
                  ),
                )}
              </strong>
            </div>
          </div>

          <section className="orders-list">
            {orders.map((order) => {
              const isExpanded =
                expandedOrder === order.orderNumber

              const isProcessing =
                processingOrder === order.orderNumber

              return (
                <article
                  className="order-card"
                  key={order.orderNumber}
                >
                  <div className="order-card-header">
                    <div>
                      <span className="order-label">ORDER NUMBER</span>
                      <h2>{order.orderNumber}</h2>
                      <p>{formatDate(order.createdAt)}</p>
                    </div>

                    <span
                      className={`order-status status-${String(
                        order.status ?? 'unknown',
                      ).toLowerCase()}`}
                    >
                      {formatStatus(order.status)}
                    </span>
                  </div>

                  <div className="order-card-content">
                    <div className="order-products-preview">
                      {order.items?.slice(0, 3).map((item) => (
                        <div
                          className="order-product-preview"
                          key={item.itemId}
                        >
                          {item.imageUrl ? (
                            <img
                              src={item.imageUrl}
                              alt={item.productName || 'Order product'}
                              loading="lazy"
                            />
                          ) : (
                            <div className="order-image-placeholder">
                              📦
                            </div>
                          )}
                        </div>
                      ))}

                      <span>
                        {order.totalItems ?? 0} item
                        {order.totalItems === 1 ? '' : 's'}
                      </span>
                    </div>

                    <div className="order-total">
                      <span>ORDER TOTAL</span>
                      <strong>
                        {formatCurrency(order.totalAmount)}
                      </strong>
                    </div>
                  </div>

                  <div className="order-payment-info">
                    <span>
                      Payment: {formatStatus(order.paymentMethod)}
                    </span>

                    <span
                      className={`payment-status payment-${String(
                        order.paymentStatus ?? 'unknown',
                      ).toLowerCase()}`}
                    >
                      {formatStatus(order.paymentStatus)}
                    </span>
                  </div>

                  <div className="order-card-actions">
                    <button
                      type="button"
                      className="order-details-button"
                      onClick={() =>
                        toggleOrderDetails(order.orderNumber)
                      }
                      aria-expanded={isExpanded}
                    >
                      {isExpanded ? 'Hide Details' : 'View Details'}
                      <span>{isExpanded ? '−' : '+'}</span>
                    </button>

                    {canCancelOrder(order.status) && (
                      <button
                        type="button"
                        className="order-cancel-button"
                        onClick={() => handleCancelOrder(order)}
                        disabled={Boolean(processingOrder)}
                      >
                        {isProcessing
                          ? 'Cancelling...'
                          : 'Cancel Order'}
                      </button>
                    )}
                  </div>

                  {isExpanded && (
                    <div className="order-details">
                      <h3>Order Items</h3>

                      <div className="order-items-list">
                        {order.items?.map((item) => (
                          <div
                            className="order-detail-item"
                            key={item.itemId}
                          >
                            {item.imageUrl ? (
                              <img
                                src={item.imageUrl}
                                alt={item.productName || 'Order product'}
                                loading="lazy"
                              />
                            ) : (
                              <div className="order-image-placeholder">
                                📦
                              </div>
                            )}

                            <div className="order-detail-product">
                              <strong>{item.productName}</strong>
                              <span>Quantity: {item.quantity}</span>
                              <span>
                                Unit price: {formatCurrency(item.unitPrice)}
                              </span>
                            </div>

                            <strong>
                              {formatCurrency(item.subtotal)}
                            </strong>
                          </div>
                        ))}
                      </div>

                      <div className="order-shipping-details">
                        <h3>Shipping Address</h3>
                        <p>
                          {order.shippingAddress}
                          <br />
                          {order.shippingCity}, {order.shippingState}
                          <br />
                          {order.shippingCountry} - {order.shippingPostalCode}
                        </p>
                      </div>

                      <div className="order-final-total">
                        <span>Total Amount</span>
                        <strong>
                          {formatCurrency(order.totalAmount)}
                        </strong>
                      </div>
                    </div>
                  )}
                </article>
              )
            })}
          </section>
        </>
      )}
    </main>
  )
}

export default Orders
