
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import api from '../../services/api'
import './AdminDashboard.css'

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

const dateFormatter = new Intl.DateTimeFormat('en-IN', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
})

const statusLabels = {
  PLACED: 'Placed',
  CONFIRMED: 'Confirmed',
  PROCESSING: 'Processing',
  SHIPPED: 'Shipped',
  OUT_FOR_DELIVERY: 'Out for Delivery',
  DELIVERED: 'Delivered',
  CANCELLED: 'Cancelled',
}

const managementLinks = [
  {
    title: 'Product Management',
    description:
      'Add products, update prices, manage stock and maintain your store catalog.',
    icon: '📦',
    path: '/admin/products',
    action: 'Manage Products',
  },
  {
    title: 'Category Management',
    description:
      'Create categories, update descriptions and control category availability.',
    icon: '🏷️',
    path: '/admin/categories',
    action: 'Manage Categories',
  },
  {
    title: 'Order Management',
    description:
      'Review customer orders, track payments and manage order fulfillment.',
    icon: '🛍️',
    path: '/admin/orders',
    action: 'Manage Orders',
  },
  {
    title: 'Payment Management',
    description:
      'Review transactions, monitor payment statuses and manage simulated payment records.',
    icon: '💳',
    path: '/admin/payments',
    action: 'Manage Payments',
  },
]

function AdminDashboard() {
  const [dashboard, setDashboard] = useState({
    products: [],
    categories: [],
    orders: [],
    payments: [],
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let isActive = true

    async function loadDashboard() {
      try {
        const [
          productsResponse,
          categoriesResponse,
          ordersResponse,
          paymentsResponse,
        ] = await Promise.all([
          api.get('/products'),
          api.get('/categories'),
          api.get('/admin/orders'),
          api.get('/admin/payments'),
        ])

        if (!isActive) return

        setDashboard({
          products: Array.isArray(productsResponse?.data)
            ? productsResponse.data
            : [],
          categories: Array.isArray(categoriesResponse?.data)
            ? categoriesResponse.data
            : [],
          orders: Array.isArray(ordersResponse?.data)
            ? ordersResponse.data
            : [],
          payments: Array.isArray(paymentsResponse?.data)
            ? paymentsResponse.data
            : [],
        })

        setError('')
      } catch (err) {
        if (isActive) {
          setError(err.message || 'Unable to load dashboard information.')
        }
      } finally {
        if (isActive) {
          setLoading(false)
        }
      }
    }

    loadDashboard()

    return () => {
      isActive = false
    }
  }, [])

  const stats = [
    {
      label: 'Total Products',
      value: dashboard.products.length,
      icon: '📦',
      description: 'Products in your store',
    },
    {
      label: 'Total Categories',
      value: dashboard.categories.length,
      icon: '🏷️',
      description: 'Available categories',
    },
    {
      label: 'Total Orders',
      value: dashboard.orders.length,
      icon: '🛍️',
      description: 'Customer orders',
    },
    {
      label: 'Payment Records',
      value: dashboard.payments.length,
      icon: '💳',
      description: 'Recorded transactions',
    },
  ]

  const recentOrders = dashboard.orders.slice(0, 5)

  const orderStatuses = [
    'PLACED',
    'CONFIRMED',
    'PROCESSING',
    'SHIPPED',
    'OUT_FOR_DELIVERY',
    'DELIVERED',
    'CANCELLED',
  ]

  if (loading) {
    return (
      <main className="admin-page">
        <div className="admin-loading">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <p>Loading your admin dashboard...</p>
        </div>
      </main>
    )
  }

  if (error) {
    return (
      <main className="admin-page">
        <div className="admin-error">
          <h2>Unable to Load Dashboard</h2>
          <p>{error}</p>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => window.location.reload()}
          >
            Try Again
          </button>
        </div>
      </main>
    )
  }

  return (
    <main className="admin-page">
      <div className="admin-container">
        <section className="admin-header">
          <div>
            <span className="admin-eyebrow">STORE MANAGEMENT</span>
            <h1>Admin Dashboard</h1>
            <p>
              Monitor your ShopSphere store and manage daily operations.
            </p>
          </div>

          <Link to="/" className="admin-store-link">
            View Store <span aria-hidden="true">↗</span>
          </Link>
        </section>

        <section className="admin-stats-grid" aria-label="Store statistics">
          {stats.map((stat) => (
            <article className="admin-stat-card" key={stat.label}>
              <div className="admin-stat-top">
                <span className="admin-stat-label">{stat.label}</span>
                <span className="admin-stat-icon" aria-hidden="true">
                  {stat.icon}
                </span>
              </div>

              <strong className="admin-stat-value">{stat.value}</strong>
              <span className="admin-stat-description">
                {stat.description}
              </span>
            </article>
          ))}
        </section>

        <section className="admin-management-section">
          <div className="admin-panel-header">
            <div>
              <h2>Management Shortcuts</h2>
              <p>Quick access to your store operations</p>
            </div>
          </div>

          <div className="admin-management-grid">
            {managementLinks.map((item) => (
              <article className="admin-management-card" key={item.path}>
                <span className="admin-management-icon" aria-hidden="true">
                  {item.icon}
                </span>

                <h3>{item.title}</h3>
                <p>{item.description}</p>

                <Link to={item.path} className="admin-management-link">
                  {item.action}
                  <span aria-hidden="true">→</span>
                </Link>
              </article>
            ))}
          </div>
        </section>

        <section className="admin-content-grid">
          <div className="admin-panel admin-orders-panel">
            <div className="admin-panel-header">
              <div>
                <h2>Recent Orders</h2>
                <p>Your latest customer orders</p>
              </div>

              <Link to="/admin/orders" className="admin-management-link">
                View All <span aria-hidden="true">→</span>
              </Link>
            </div>

            {recentOrders.length === 0 ? (
              <div className="admin-empty-state">
                <span aria-hidden="true">🛍️</span>
                <h3>No orders yet</h3>
                <p>Customer orders will appear here.</p>
              </div>
            ) : (
              <div className="admin-table-wrapper">
                <table className="admin-orders-table">
                  <thead>
                    <tr>
                      <th>Order Number</th>
                      <th>Date</th>
                      <th>Amount</th>
                      <th>Status</th>
                    </tr>
                  </thead>

                  <tbody>
                    {recentOrders.map((order) => (
                      <tr key={order.orderId}>
                        <td>
                          <strong>{order.orderNumber}</strong>
                        </td>
                        <td>
                          {order.createdAt
                            ? dateFormatter.format(new Date(order.createdAt))
                            : '—'}
                        </td>
                        <td>
                          {currencyFormatter.format(
                            Number(order.totalAmount) || 0,
                          )}
                        </td>
                        <td>
                          <span
                            className={`admin-status status-${String(
                              order.status,
                            ).toLowerCase()}`}
                          >
                            {statusLabels[order.status] || order.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div className="admin-panel admin-status-panel">
            <div className="admin-panel-header">
              <div>
                <h2>Order Overview</h2>
                <p>Orders grouped by status</p>
              </div>
            </div>

            <div className="admin-status-list">
              {orderStatuses.map((status) => {
                const count = dashboard.orders.filter(
                  (order) => order.status === status,
                ).length

                return (
                  <div className="admin-status-row" key={status}>
                    <span>{statusLabels[status]}</span>
                    <strong>{count}</strong>
                  </div>
                )
              })}
            </div>
          </div>
        </section>

        <section className="admin-footer-note">
          <span aria-hidden="true">🔒</span>
          <p>
            ShopSphere administration is restricted to authorized
            administrators.
          </p>
        </section>
      </div>
    </main>
  )
}

export default AdminDashboard
