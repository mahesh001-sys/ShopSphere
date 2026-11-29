
import { useCallback, useEffect, useMemo, useState } from 'react'

import api from '../../services/api'
import './AdminPayments.css'

const PAYMENT_STATUSES = ['PENDING', 'SUCCESS', 'FAILED', 'REFUNDED']

const NEXT_STATUSES = {
  PENDING: ['SUCCESS', 'FAILED'],
  SUCCESS: ['REFUNDED'],
  FAILED: [],
  REFUNDED: [],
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
  return String(status)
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

function AdminPayments() {
  const [payments, setPayments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [expandedPayment, setExpandedPayment] = useState(null)
  const [selectedStatuses, setSelectedStatuses] = useState({})
  const [updatingTransaction, setUpdatingTransaction] = useState(null)

  useEffect(() => {
    let isActive = true

    const fetchPayments = async () => {
      try {
        const response = await api.get('/admin/payments')

        if (isActive) {
          setPayments(Array.isArray(response?.data) ? response.data : [])
        }
      } catch (err) {
        if (isActive) {
          setError(err.message || 'Unable to load payment records.')
        }
      } finally {
        if (isActive) {
          setLoading(false)
        }
      }
    }

    fetchPayments()

    return () => {
      isActive = false
    }
  }, [])

  const loadPayments = useCallback(async () => {
    setLoading(true)
    setError('')
    setSuccess('')

    try {
      const response = await api.get('/admin/payments')

      setPayments(Array.isArray(response?.data) ? response.data : [])
    } catch (err) {
      setError(err.message || 'Unable to load payment records.')
    } finally {
      setLoading(false)
    }
  }, [])

  const filteredPayments = useMemo(() => {
    const query = searchTerm.trim().toLowerCase()

    return payments.filter((payment) => {
      const matchesStatus =
        statusFilter === 'ALL' || payment.status === statusFilter

      const matchesSearch =
        !query ||
        payment.transactionId?.toLowerCase().includes(query) ||
        payment.orderNumber?.toLowerCase().includes(query) ||
        payment.paymentMethod?.toLowerCase().includes(query) ||
        payment.failureReason?.toLowerCase().includes(query)

      return matchesStatus && matchesSearch
    })
  }, [payments, searchTerm, statusFilter])

  const stats = useMemo(
    () => ({
      total: payments.length,
      pending: payments.filter(
        (payment) => payment.status === 'PENDING',
      ).length,
      success: payments.filter(
        (payment) => payment.status === 'SUCCESS',
      ).length,
      failed: payments.filter(
        (payment) => payment.status === 'FAILED',
      ).length,
      refunded: payments.filter(
        (payment) => payment.status === 'REFUNDED',
      ).length,
    }),
    [payments],
  )

  const handleStatusSelection = (transactionId, status) => {
    setSelectedStatuses((previous) => ({
      ...previous,
      [transactionId]: status,
    }))
  }

  const handleStatusUpdate = async (payment) => {
    const newStatus = selectedStatuses[payment.transactionId]

    if (
      !newStatus ||
      !NEXT_STATUSES[payment.status]?.includes(newStatus)
    ) {
      setError('Please select a valid next payment status.')
      return
    }

    let confirmationMessage =
      `Update transaction ${payment.transactionId} from ` +
      `${formatStatus(payment.status)} to ${formatStatus(newStatus)}?`

    if (newStatus === 'REFUNDED') {
      confirmationMessage +=
        '\n\nThis updates the simulated payment record only. ' +
        'No actual money will be refunded.'
    }

    if (newStatus === 'SUCCESS') {
      confirmationMessage +=
        '\n\nThis marks the simulated payment as successful. ' +
        'No actual payment will be collected.'
    }

    if (!window.confirm(confirmationMessage)) {
      return
    }

    setUpdatingTransaction(payment.transactionId)
    setError('')
    setSuccess('')

    try {
      const response = await api.put(
        `/admin/payments/${encodeURIComponent(payment.transactionId)}/status`,
        { status: newStatus },
      )

      if (!response?.data) {
        throw new Error('The server did not return the updated payment.')
      }

      setPayments((previous) =>
        previous.map((item) =>
          item.transactionId === payment.transactionId
            ? response.data
            : item,
        ),
      )

      setSelectedStatuses((previous) => ({
        ...previous,
        [payment.transactionId]: '',
      }))

      setSuccess(
        `Transaction ${payment.transactionId} updated to ${formatStatus(newStatus)}.`,
      )
    } catch (err) {
      setError(err.message || 'Unable to update payment status.')
    } finally {
      setUpdatingTransaction(null)
    }
  }

  const togglePaymentDetails = (transactionId) => {
    setExpandedPayment((previous) =>
      previous === transactionId ? null : transactionId,
    )
  }

  return (
    <main className="admin-payments-page">
      <div className="page-container section-padding">
        <div className="admin-payments-header">
          <div>
            <span className="admin-payments-eyebrow">
              STORE MANAGEMENT
            </span>
            <h1>Payment Management</h1>
            <p>
              Review payment transactions, monitor statuses and manage
              simulated payment records.
            </p>
          </div>

          <button
            type="button"
            className="admin-payments-refresh"
            onClick={loadPayments}
            disabled={loading}
          >
            <span aria-hidden="true">↻</span>
            {loading ? 'Refreshing...' : 'Refresh Payments'}
          </button>
        </div>

        {error && (
          <div className="admin-payments-alert error" role="alert">
            {error}
          </div>
        )}

        {success && (
          <div className="admin-payments-alert success" role="status">
            {success}
          </div>
        )}

        <section className="admin-payments-stats">
          <article className="admin-payment-stat">
            <span>Total Payments</span>
            <strong>{stats.total}</strong>
            <small>All recorded transactions</small>
          </article>

          <article className="admin-payment-stat">
            <span>Pending</span>
            <strong>{stats.pending}</strong>
            <small>Awaiting confirmation</small>
          </article>

          <article className="admin-payment-stat">
            <span>Successful</span>
            <strong>{stats.success}</strong>
            <small>Successful records</small>
          </article>

          <article className="admin-payment-stat">
            <span>Failed</span>
            <strong>{stats.failed}</strong>
            <small>Failed transactions</small>
          </article>

          <article className="admin-payment-stat">
            <span>Refunded</span>
            <strong>{stats.refunded}</strong>
            <small>Marked as refunded</small>
          </article>
        </section>

        <section className="admin-payments-content">
          <div className="admin-payments-toolbar">
            <div>
              <h2>All Transactions</h2>
              <p>Search and review payment records in your store.</p>
            </div>

            <div className="admin-payments-filters">
              <input
                type="search"
                placeholder="Search transaction, order or method..."
                value={searchTerm}
                onChange={(event) => setSearchTerm(event.target.value)}
                aria-label="Search payment transactions"
              />

              <select
                value={statusFilter}
                onChange={(event) => setStatusFilter(event.target.value)}
                aria-label="Filter payments by status"
              >
                <option value="ALL">All Statuses</option>
                {PAYMENT_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {formatStatus(status)}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {loading ? (
            <div className="admin-payments-message">
              <div className="loading-spinner" />
              <p>Loading payment records...</p>
            </div>
          ) : filteredPayments.length === 0 ? (
            <div className="admin-payments-message">
              <span
                className="admin-payments-empty-icon"
                aria-hidden="true"
              >
                💳
              </span>
              <h3>
                {payments.length === 0
                  ? 'No payment records yet'
                  : 'No matching payments'}
              </h3>
              <p>
                {payments.length === 0
                  ? 'Payment transactions will appear here.'
                  : 'Try changing your search or status filter.'}
              </p>
            </div>
          ) : (
            <div className="admin-payments-list">
              {filteredPayments.map((payment) => {
                const availableStatuses =
                  NEXT_STATUSES[payment.status] || []

                const isExpanded =
                  expandedPayment === payment.transactionId

                const isUpdating =
                  updatingTransaction === payment.transactionId

                return (
                  <article
                    className="admin-payment-card"
                    key={payment.transactionId}
                  >
                    <div className="admin-payment-main">
                      <div className="admin-payment-identity">
                        <span className="admin-payment-label">
                          TRANSACTION ID
                        </span>
                        <strong>{payment.transactionId}</strong>
                        <small>{formatDate(payment.createdAt)}</small>
                      </div>

                      <div className="admin-payment-order">
                        <span className="admin-payment-label">
                          ORDER NUMBER
                        </span>
                        <strong>{payment.orderNumber || 'N/A'}</strong>
                        <small>Order ID: #{payment.orderId ?? 'N/A'}</small>
                      </div>

                      <div className="admin-payment-total">
                        <span className="admin-payment-label">
                          PAYMENT AMOUNT
                        </span>
                        <strong>
                          {currencyFormatter.format(
                            Number(payment.amount || 0),
                          )}
                        </strong>
                        <small>
                          {payment.paymentMethod || 'Not specified'}
                        </small>
                      </div>

                      <div className="admin-payment-status">
                        <span
                          className={`admin-payment-badge status-${String(
                            payment.status,
                          ).toLowerCase()}`}
                        >
                          {formatStatus(payment.status)}
                        </span>
                      </div>

                      <button
                        type="button"
                        className="admin-payment-details-button"
                        onClick={() =>
                          togglePaymentDetails(payment.transactionId)
                        }
                        aria-expanded={isExpanded}
                      >
                        {isExpanded ? 'Hide Details' : 'View Details'}
                      </button>
                    </div>

                    {isExpanded && (
                      <div className="admin-payment-expanded">
                        <div className="admin-payment-detail-grid">
                          <section>
                            <h3>Transaction Information</h3>
                            <p>
                              <strong>Transaction ID:</strong>{' '}
                              {payment.transactionId}
                            </p>
                            <p>
                              <strong>Payment ID:</strong>{' '}
                              {payment.paymentId ?? 'Not available'}
                            </p>
                            <p>
                              <strong>Order Number:</strong>{' '}
                              {payment.orderNumber || 'Not available'}
                            </p>
                            <p>
                              <strong>Order ID:</strong>{' '}
                              {payment.orderId ?? 'Not available'}
                            </p>
                          </section>

                          <section>
                            <h3>Payment Information</h3>
                            <p>
                              <strong>Method:</strong>{' '}
                              {payment.paymentMethod || 'Not available'}
                            </p>
                            <p>
                              <strong>Amount:</strong>{' '}
                              {currencyFormatter.format(
                                Number(payment.amount || 0),
                              )}
                            </p>
                            <p>
                              <strong>Status:</strong>{' '}
                              {formatStatus(payment.status || 'UNKNOWN')}
                            </p>
                            <p>
                              <strong>Failure Reason:</strong>{' '}
                              {payment.failureReason || 'None recorded'}
                            </p>
                          </section>

                          <section>
                            <h3>Transaction Timeline</h3>
                            <p>
                              <strong>Created:</strong>{' '}
                              {formatDate(payment.createdAt)}
                            </p>
                            <p>
                              <strong>Last Updated:</strong>{' '}
                              {formatDate(payment.updatedAt)}
                            </p>
                          </section>
                        </div>

                        <div className="admin-payment-update">
                          <div>
                            <h3>Update Payment Status</h3>
                            {availableStatuses.length > 0 ? (
                              <p>
                                Select one of the permitted next statuses.
                              </p>
                            ) : (
                              <p>
                                This payment has reached a final status.
                              </p>
                            )}
                          </div>

                          {availableStatuses.length > 0 && (
                            <div className="admin-payment-update-controls">
                              <select
                                value={
                                  selectedStatuses[payment.transactionId] || ''
                                }
                                onChange={(event) =>
                                  handleStatusSelection(
                                    payment.transactionId,
                                    event.target.value,
                                  )
                                }
                                disabled={isUpdating}
                                aria-label={`Next status for ${payment.transactionId}`}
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
                                onClick={() => handleStatusUpdate(payment)}
                                disabled={
                                  isUpdating ||
                                  !selectedStatuses[payment.transactionId]
                                }
                              >
                                {isUpdating ? 'Updating...' : 'Update Status'}
                              </button>
                            </div>
                          )}
                        </div>

                        <p className="admin-payment-simulation-note">
                          Payment processing is simulated. Status changes
                          update application records only and do not collect
                          or return actual funds.
                        </p>
                      </div>
                    )}
                  </article>
                )
              })}
            </div>
          )}

          {!loading && filteredPayments.length > 0 && (
            <div className="admin-payments-footer">
              Showing {filteredPayments.length} of {payments.length} payments
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default AdminPayments
