
import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'

import { useAuth } from '../../context/useAuth'
import api from '../../services/api'
import './Cart.css'

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function Cart() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()

  const [cart, setCart] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busyItemId, setBusyItemId] = useState(null)
  const [removingItemId, setRemovingItemId] = useState(null)
  const [clearing, setClearing] = useState(false)

  const loadCart = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(null)
      setLoading(false)
      return
    }

    setLoading(true)
    setError('')
    setMessage('')

    try {
      const response = await api.get('/cart')
      setCart(response.data)
    } catch (err) {
      setError(err.message || 'Unable to load your shopping cart.')
    } finally {
      setLoading(false)
    }
  }, [isAuthenticated])

  useEffect(() => {
    let cancelled = false

    async function fetchCart() {
      if (!isAuthenticated) {
        setLoading(false)
        return
      }

      try {
        const response = await api.get('/cart')

        if (!cancelled) {
          setCart(response.data)
          setError('')
        }
      } catch (err) {
        if (!cancelled) {
          setError(err.message || 'Unable to load your shopping cart.')
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    fetchCart()

    return () => {
      cancelled = true
    }
  }, [isAuthenticated])

  const updateQuantity = async (item, newQuantity) => {
    if (
      newQuantity < 1 ||
      busyItemId !== null ||
      removingItemId !== null ||
      clearing
    ) {
      return
    }

    setBusyItemId(item.itemId)
    setError('')
    setMessage('')

    try {
      const response = await api.put(
        `/cart/items/${item.itemId}`,
        { quantity: newQuantity },
      )

      setCart(response.data)
      setMessage('Cart quantity updated successfully.')
    } catch (err) {
      setError(err.message || 'Unable to update the quantity.')
    } finally {
      setBusyItemId(null)
    }
  }

  const removeItem = async (itemId) => {
    if (busyItemId !== null || removingItemId !== null || clearing) {
      return
    }

    setRemovingItemId(itemId)
    setError('')
    setMessage('')

    try {
      const response = await api.delete(`/cart/items/${itemId}`)
      setCart(response.data)
      setMessage('Product removed from your cart.')
    } catch (err) {
      setError(err.message || 'Unable to remove this product.')
    } finally {
      setRemovingItemId(null)
    }
  }

  const clearCart = async () => {
    if (
      !cart?.items?.length ||
      clearing ||
      busyItemId !== null ||
      removingItemId !== null
    ) {
      return
    }

    setClearing(true)
    setError('')
    setMessage('')

    try {
      const response = await api.delete('/cart')
      setCart(response.data)
      setMessage('Your shopping cart has been cleared.')
    } catch (err) {
      setError(err.message || 'Unable to clear your cart.')
    } finally {
      setClearing(false)
    }
  }

  if (!isAuthenticated) {
    return (
      <main className="cart-page">
        <div className="cart-empty-state">
          <div className="cart-empty-icon">🛍️</div>
          <h1>Sign in to view your cart</h1>
          <p>Please sign in to access your shopping cart.</p>

          <button
            type="button"
            className="cart-primary-button"
            onClick={() => navigate('/login')}
          >
            Sign In
          </button>
        </div>
      </main>
    )
  }

  if (loading) {
    return (
      <main className="cart-page">
        <div className="cart-loading">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading cart...</span>
          </div>
          <p>Loading your shopping cart...</p>
        </div>
      </main>
    )
  }

  if (error && !cart) {
    return (
      <main className="cart-page">
        <div className="cart-empty-state">
          <h1>Unable to load your cart</h1>
          <p>{error}</p>

          <button
            type="button"
            className="cart-primary-button"
            onClick={loadCart}
          >
            Try Again
          </button>
        </div>
      </main>
    )
  }

  const items = cart?.items || []
  const totalAmount = Number(cart?.totalAmount || 0)
  const totalItems = Number(cart?.totalItems || 0)

  const cartOperationInProgress =
    clearing || busyItemId !== null || removingItemId !== null

  return (
    <main className="cart-page">
      <div className="cart-container">
        <div className="cart-heading">
          <div>
            <span className="cart-eyebrow">YOUR SHOPPING SPACE</span>
            <h1>Shopping Cart</h1>
            <p>
              {totalItems} {totalItems === 1 ? 'item' : 'items'} in your cart
            </p>
          </div>

          {items.length > 0 && (
            <button
              type="button"
              className="cart-clear-button"
              onClick={clearCart}
              disabled={cartOperationInProgress}
            >
              {clearing ? 'Clearing...' : 'Clear Cart'}
            </button>
          )}
        </div>

        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}

        {message && (
          <div className="alert alert-success" role="status">
            {message}
          </div>
        )}

        {items.length === 0 ? (
          <div className="cart-empty-state">
            <div className="cart-empty-icon">🛒</div>
            <h2>Your cart is looking a little empty</h2>
            <p>
              Discover something you love and add it to your shopping cart.
            </p>

            <Link to="/products" className="cart-primary-button">
              Explore Products
            </Link>
          </div>
        ) : (
          <div className="cart-layout">
            <section className="cart-items-section">
              <div className="cart-items-header">
                <h2>Your Items</h2>
                <span>{items.length} products</span>
              </div>

              <div className="cart-items-list">
                {items.map((item) => (
                  <article className="cart-item" key={item.itemId}>
                    <Link
                      to={`/products/${item.productId}`}
                      className="cart-item-image"
                    >
                      {item.imageUrl ? (
                        <img
                          src={item.imageUrl}
                          alt={item.productName}
                        />
                      ) : (
                        <span>✦</span>
                      )}
                    </Link>

                    <div className="cart-item-details">
                      <Link
                        to={`/products/${item.productId}`}
                        className="cart-item-name"
                      >
                        {item.productName}
                      </Link>

                      <p className="cart-item-unit-price">
                        {currencyFormatter.format(Number(item.unitPrice))}
                        <span> / unit</span>
                      </p>

                      <div className="cart-item-actions">
                        <div className="cart-quantity-control">
                          <button
                            type="button"
                            aria-label={`Decrease quantity of ${item.productName}`}
                            onClick={() =>
                              updateQuantity(item, item.quantity - 1)
                            }
                            disabled={
                              item.quantity <= 1 || cartOperationInProgress
                            }
                          >
                            −
                          </button>

                          <span aria-live="polite">
                            {busyItemId === item.itemId
                              ? '...'
                              : item.quantity}
                          </span>

                          <button
                            type="button"
                            aria-label={`Increase quantity of ${item.productName}`}
                            onClick={() =>
                              updateQuantity(item, item.quantity + 1)
                            }
                            disabled={cartOperationInProgress}
                          >
                            +
                          </button>
                        </div>

                        <button
                          type="button"
                          className="cart-remove-button"
                          onClick={() => removeItem(item.itemId)}
                          disabled={cartOperationInProgress}
                        >
                          {removingItemId === item.itemId
                            ? 'Removing...'
                            : 'Remove'}
                        </button>
                      </div>
                    </div>

                    <div className="cart-item-subtotal">
                      {currencyFormatter.format(Number(item.subtotal))}
                    </div>
                  </article>
                ))}
              </div>

              <Link to="/products" className="cart-continue-link">
                ← Continue Shopping
              </Link>
            </section>

            <aside className="cart-summary">
              <h2>Order Summary</h2>

              <div className="cart-summary-row">
                <span>Items ({totalItems})</span>
                <span>{currencyFormatter.format(totalAmount)}</span>
              </div>

              <div className="cart-summary-row">
                <span>Shipping</span>
                <span className="cart-shipping-note">
                  Calculated later
                </span>
              </div>

              <div className="cart-summary-divider" />

              <div className="cart-summary-total">
                <span>Subtotal</span>
                <strong>
                  {currencyFormatter.format(totalAmount)}
                </strong>
              </div>

              <p className="cart-summary-note">
                Shipping charges, if applicable, will be determined during
                checkout.
              </p>

              <button
                type="button"
                className="cart-checkout-button"
                onClick={() => navigate('/checkout')}
                disabled={cartOperationInProgress || items.length === 0}
              >
                Proceed to Checkout
              </button>

              <div className="cart-security-note">
                <span>✓</span>
                Secure account access
              </div>
            </aside>
          </div>
        )}
      </div>
    </main>
  )
}

export default Cart
