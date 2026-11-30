
import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'

import { useAuth } from '../../context/useAuth'
import api from '../../services/api'

import './Checkout.css'

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

const initialForm = {
  shippingAddress: '',
  shippingCity: '',
  shippingState: '',
  shippingCountry: 'India',
  shippingPostalCode: '',
  paymentMethod: 'COD',
}

const paymentMethods = [
  {
    value: 'COD',
    label: 'Cash on Delivery',
    description: 'Pay when your order arrives.',
  },
  {
    value: 'UPI',
    label: 'UPI',
    description: 'Simulated UPI payment for demonstration.',
  },
  {
    value: 'CARD',
    label: 'Credit / Debit Card',
    description: 'Simulated card payment for demonstration.',
  },
  {
    value: 'NET_BANKING',
    label: 'Net Banking',
    description: 'Simulated net banking payment for demonstration.',
  },
]

const requiredFields = [
  ['shippingAddress', 'Shipping address', 255],
  ['shippingCity', 'City', 100],
  ['shippingState', 'State', 100],
  ['shippingCountry', 'Country', 100],
  ['shippingPostalCode', 'Postal code', 20],
]

function Checkout() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()

  const [cart, setCart] = useState(null)
  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})

  useEffect(() => {
    let active = true

    async function fetchCart() {
      try {
        const response = await api.get('/cart')

        if (active) {
          setCart(response.data)
        }
      } catch (err) {
        if (active) {
          setError(err.message || 'Unable to load your cart.')
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    if (isAuthenticated) {
      fetchCart()
    }

    return () => {
      active = false
    }
  }, [isAuthenticated])

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((current) => ({
      ...current,
      [name]: value,
    }))

    setFieldErrors((current) => ({
      ...current,
      [name]: '',
    }))

    setError('')
  }

  const validateForm = () => {
    const errors = {}

    requiredFields.forEach(([field, label, maxLength]) => {
      const value = form[field].trim()

      if (!value) {
        errors[field] = `${label} is required.`
      } else if (value.length > maxLength) {
        errors[field] =
          `${label} cannot exceed ${maxLength} characters.`
      }
    })

    if (
      !paymentMethods.some(
        (method) => method.value === form.paymentMethod,
      )
    ) {
      errors.paymentMethod = 'Select a valid payment method.'
    }

    setFieldErrors(errors)

    return Object.keys(errors).length === 0
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (submitting || !cart?.items?.length) {
      return
    }

    setError('')

    if (!validateForm()) {
      return
    }

    setSubmitting(true)

    try {
      // STEP 1: Create the order.
      const orderResponse = await api.post('/orders', {
        shippingAddress: form.shippingAddress.trim(),
        shippingCity: form.shippingCity.trim(),
        shippingState: form.shippingState.trim(),
        shippingCountry: form.shippingCountry.trim(),
        shippingPostalCode: form.shippingPostalCode.trim(),
        paymentMethod: form.paymentMethod,
      })

      const order = orderResponse?.data

      if (!order?.orderNumber) {
        throw new Error(
          'Order response is incomplete. Please check My Orders before trying again.',
        )
      }

      // STEP 2: COD does not require online payment initiation.
      if (form.paymentMethod === 'COD') {
        navigate('/orders', {
          replace: true,
          state: {
            orderNumber: order.orderNumber,
            message: 'Your order has been placed successfully.',
          },
        })

        return
      }

      // STEP 3: Initiate simulated online payment.
      try {
        const paymentResponse = await api.post('/payments/initiate', {
          orderNumber: order.orderNumber,
          paymentMethod: form.paymentMethod,
        })

        const payment = paymentResponse?.data

        if (!payment?.transactionId) {
          throw new Error(
            'Payment transaction could not be created.',
          )
        }

        // STEP 4: Confirm the simulated payment.
        await api.post(
          `/payments/${encodeURIComponent(payment.transactionId)}/confirm`,
        )

        // STEP 5: Navigate after successful payment.
        navigate('/orders', {
          replace: true,
          state: {
            orderNumber: order.orderNumber,
            message:
              'Your order has been placed and simulated payment completed successfully.',
          },
        })
      } catch (paymentError) {
        // The order already exists. Never submit it again automatically.
        navigate('/orders', {
          replace: true,
          state: {
            orderNumber: order.orderNumber,
            message:
              `Your order was placed, but payment could not be completed. ${paymentError.message} Please check your payment status before taking further action.`,
          },
        })
      }
    } catch (err) {
      setError(err.message || 'Unable to place your order.')
    } finally {
      setSubmitting(false)
    }
  }

  if (!isAuthenticated) {
    return (
      <main className="checkout-page">
        <div className="checkout-message">
          <h1>Sign in to continue</h1>
          <p>Please sign in before placing your order.</p>
          <Link to="/login" className="checkout-primary-button">
            Sign In
          </Link>
        </div>
      </main>
    )
  }

  if (loading) {
    return (
      <main className="checkout-page">
        <div className="checkout-message">
          <div className="checkout-spinner" />
          <p>Preparing your checkout...</p>
        </div>
      </main>
    )
  }

  if (error && !cart) {
    return (
      <main className="checkout-page">
        <div className="checkout-message">
          <h1>Unable to load checkout</h1>
          <p>{error}</p>
          <Link to="/cart" className="checkout-primary-button">
            Return to Cart
          </Link>
        </div>
      </main>
    )
  }

  const items = cart?.items || []
  const totalAmount = Number(cart?.totalAmount || 0)
  const totalItems = Number(cart?.totalItems || 0)

  if (items.length === 0) {
    return (
      <main className="checkout-page">
        <div className="checkout-message">
          <div className="checkout-empty-icon">🛒</div>
          <h1>Your cart is empty</h1>
          <p>Add products before proceeding to checkout.</p>
          <Link to="/products" className="checkout-primary-button">
            Explore Products
          </Link>
        </div>
      </main>
    )
  }

  return (
    <main className="checkout-page">
      <div className="checkout-container">
        <header className="checkout-header">
          <div>
            <span className="checkout-eyebrow">
              YOUR SHOPPING SPACE
            </span>
            <h1>Checkout</h1>
            <p>Complete your shipping details and place your order.</p>
          </div>

          <Link to="/cart" className="checkout-back-link">
            ← Back to Cart
          </Link>
        </header>

        {error && (
          <div className="checkout-alert" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate>
          <div className="checkout-layout">
            <div className="checkout-main">
              <section className="checkout-card">
                <div className="checkout-section-heading">
                  <span className="checkout-step">01</span>
                  <div>
                    <h2>Shipping Information</h2>
                    <p>Where should we deliver your order?</p>
                  </div>
                </div>

                <div className="checkout-form-grid">
                  <div className="checkout-field checkout-field-full">
                    <label htmlFor="shippingAddress">
                      Street Address *
                    </label>
                    <textarea
                      id="shippingAddress"
                      name="shippingAddress"
                      rows="3"
                      maxLength="255"
                      placeholder="House number, street, area"
                      value={form.shippingAddress}
                      onChange={handleChange}
                      aria-invalid={Boolean(fieldErrors.shippingAddress)}
                      aria-describedby={
                        fieldErrors.shippingAddress
                          ? 'shippingAddress-error'
                          : undefined
                      }
                    />
                    {fieldErrors.shippingAddress && (
                      <span
                        id="shippingAddress-error"
                        className="checkout-field-error"
                      >
                        {fieldErrors.shippingAddress}
                      </span>
                    )}
                  </div>

                  <div className="checkout-field">
                    <label htmlFor="shippingCity">City *</label>
                    <input
                      id="shippingCity"
                      name="shippingCity"
                      type="text"
                      maxLength="100"
                      placeholder="e.g. Hyderabad"
                      value={form.shippingCity}
                      onChange={handleChange}
                      aria-invalid={Boolean(fieldErrors.shippingCity)}
                    />
                    {fieldErrors.shippingCity && (
                      <span className="checkout-field-error">
                        {fieldErrors.shippingCity}
                      </span>
                    )}
                  </div>

                  <div className="checkout-field">
                    <label htmlFor="shippingState">State *</label>
                    <input
                      id="shippingState"
                      name="shippingState"
                      type="text"
                      maxLength="100"
                      placeholder="e.g. Telangana"
                      value={form.shippingState}
                      onChange={handleChange}
                      aria-invalid={Boolean(fieldErrors.shippingState)}
                    />
                    {fieldErrors.shippingState && (
                      <span className="checkout-field-error">
                        {fieldErrors.shippingState}
                      </span>
                    )}
                  </div>

                  <div className="checkout-field">
                    <label htmlFor="shippingCountry">Country *</label>
                    <input
                      id="shippingCountry"
                      name="shippingCountry"
                      type="text"
                      maxLength="100"
                      value={form.shippingCountry}
                      onChange={handleChange}
                      aria-invalid={Boolean(fieldErrors.shippingCountry)}
                    />
                    {fieldErrors.shippingCountry && (
                      <span className="checkout-field-error">
                        {fieldErrors.shippingCountry}
                      </span>
                    )}
                  </div>

                  <div className="checkout-field">
                    <label htmlFor="shippingPostalCode">
                      Postal Code *
                    </label>
                    <input
                      id="shippingPostalCode"
                      name="shippingPostalCode"
                      type="text"
                      maxLength="20"
                      placeholder="e.g. 500081"
                      value={form.shippingPostalCode}
                      onChange={handleChange}
                      aria-invalid={Boolean(fieldErrors.shippingPostalCode)}
                    />
                    {fieldErrors.shippingPostalCode && (
                      <span className="checkout-field-error">
                        {fieldErrors.shippingPostalCode}
                      </span>
                    )}
                  </div>
                </div>
              </section>

              <section className="checkout-card">
                <div className="checkout-section-heading">
                  <span className="checkout-step">02</span>
                  <div>
                    <h2>Payment Method</h2>
                    <p>Choose how you want to pay.</p>
                  </div>
                </div>

                <div className="checkout-payment-options">
                  {paymentMethods.map((method) => (
                    <label
                      className={`checkout-payment-option ${
                        form.paymentMethod === method.value
                          ? 'selected'
                          : ''
                      }`}
                      key={method.value}
                    >
                      <input
                        type="radio"
                        name="paymentMethod"
                        value={method.value}
                        checked={form.paymentMethod === method.value}
                        onChange={handleChange}
                      />
                      <span className="checkout-radio-indicator" />
                      <span className="checkout-payment-text">
                        <strong>{method.label}</strong>
                        <small>{method.description}</small>
                      </span>
                    </label>
                  ))}
                </div>

                {fieldErrors.paymentMethod && (
                  <span className="checkout-field-error">
                    {fieldErrors.paymentMethod}
                  </span>
                )}

                <p className="checkout-payment-disclaimer">
                  Demo notice: Online payment options are simulated.
                  No real card or UPI transaction will be processed.
                </p>
              </section>
            </div>

            <aside className="checkout-summary">
              <h2>Order Summary</h2>

              <div className="checkout-summary-products">
                {items.map((item) => (
                  <div
                    className="checkout-summary-product"
                    key={item.itemId}
                  >
                    {item.imageUrl ? (
                      <img
                        src={item.imageUrl}
                        alt={item.productName}
                      />
                    ) : (
                      <div className="checkout-product-placeholder">
                        📦
                      </div>
                    )}

                    <div>
                      <strong>{item.productName}</strong>
                      <span>Qty: {item.quantity}</span>
                    </div>

                    <strong>
                      {currencyFormatter.format(Number(item.subtotal))}
                    </strong>
                  </div>
                ))}
              </div>

              <div className="checkout-summary-row">
                <span>Items ({totalItems})</span>
                <span>{currencyFormatter.format(totalAmount)}</span>
              </div>

              <div className="checkout-summary-row">
                <span>Shipping</span>
                <span>Calculated by store</span>
              </div>

              <div className="checkout-summary-total">
                <span>Order Total</span>
                <strong>
                  {currencyFormatter.format(totalAmount)}
                </strong>
              </div>

              <button
                type="submit"
                className="checkout-place-order-button"
                disabled={submitting || loading || items.length === 0}
              >
                {submitting
                  ? 'Processing Order...'
                  : 'Place Order'}
              </button>

              <p className="checkout-secure-note">
                ✓ Your order is submitted securely to ShopSphere.
              </p>
            </aside>
          </div>
        </form>
      </div>
    </main>
  )
}

export default Checkout
