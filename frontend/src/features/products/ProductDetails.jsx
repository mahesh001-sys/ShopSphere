
import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'

import api from '../../services/api'
import { useAuth } from '../../context/useAuth'
import './ProductDetails.css'

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function ProductDetails() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()

  const [product, setProduct] = useState(null)
  const [quantity, setQuantity] = useState(1)
  const [loading, setLoading] = useState(true)
  const [addingToCart, setAddingToCart] = useState(false)
  const [error, setError] = useState('')
  const [cartMessage, setCartMessage] = useState('')
  const [imageFailed, setImageFailed] = useState(false)

  useEffect(() => {
    let ignore = false

    async function loadProduct() {
      setLoading(true)
      setError('')
      setProduct(null)
      setQuantity(1)
      setImageFailed(false)
      setCartMessage('')

      try {
        if (!/^\d+$/.test(id)) {
          throw new Error('Invalid product ID.')
        }

        const response = await api.get(`/products/${id}`)

        if (!ignore) {
          if (!response.data || response.data.active === false) {
            throw new Error('This product is currently unavailable.')
          }

          setProduct(response.data)
        }
      } catch (err) {
        if (!ignore) {
          setError(err.message || 'Unable to load product details.')
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadProduct()

    return () => {
      ignore = true
    }
  }, [id])

  const decreaseQuantity = () => {
    setQuantity((current) => Math.max(1, current - 1))
  }

  const increaseQuantity = () => {
    setQuantity((current) =>
      Math.min(Number(product?.stock) || 1, current + 1),
    )
  }

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      navigate('/login')
      return
    }

    if (!product || product.stock < 1) {
      return
    }

    setAddingToCart(true)
    setError('')
    setCartMessage('')

    try {
      const response = await api.post('/cart/items', {
        productId: product.id,
        quantity,
      })

      setCartMessage(
        response.message || 'Product added to your cart successfully.',
      )
    } catch (err) {
      setError(err.message || 'Unable to add this product to your cart.')
    } finally {
      setAddingToCart(false)
    }
  }

  if (loading) {
    return (
      <main className="product-details-page">
        <div className="product-details-message">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading product...</span>
          </div>
          <p>Loading product details...</p>
        </div>
      </main>
    )
  }

  if (error && !product) {
    return (
      <main className="product-details-page">
        <div className="product-details-message">
          <h2>Product unavailable</h2>
          <p>{error}</p>
          <Link to="/products" className="btn btn-primary">
            Back to Products
          </Link>
        </div>
      </main>
    )
  }

  if (!product) {
    return null
  }

  const isInStock = Number(product.stock) > 0

  return (
    <main className="product-details-page">
      <div className="container product-details-container">
        <nav className="product-breadcrumb" aria-label="Breadcrumb">
          <Link to="/">Home</Link>
          <span>/</span>
          <Link to="/products">Products</Link>
          <span>/</span>
          <span>{product.name}</span>
        </nav>

        <section className="product-details-card">
          <div className="product-details-image">
            {product.imageUrl && !imageFailed ? (
              <img
                src={product.imageUrl}
                alt={product.name}
                onError={() => setImageFailed(true)}
              />
            ) : (
              <div className="product-details-image-placeholder">
                <span>✦</span>
                <p>Product image unavailable</p>
              </div>
            )}
          </div>

          <div className="product-details-info">
            <span className="product-details-eyebrow">
              SHOPSPHERE COLLECTION
            </span>

            <h1>{product.name}</h1>

            <div className="product-details-price">
              {currencyFormatter.format(Number(product.price))}
            </div>

            <div
              className={`product-details-stock ${
                isInStock ? 'available' : 'unavailable'
              }`}
            >
              <span className="stock-indicator" />
              {isInStock
                ? `${product.stock} units available`
                : 'Currently out of stock'}
            </div>

            <div className="product-details-divider" />

            <h2>Product Description</h2>

            <p className="product-details-description">
              {product.description ||
                'Discover quality and value with this ShopSphere product.'}
            </p>

            {isInStock && (
              <div className="product-quantity-section">
                <label htmlFor="product-quantity">Quantity</label>

                <div className="product-quantity-control">
                  <button
                    type="button"
                    onClick={decreaseQuantity}
                    disabled={quantity <= 1}
                    aria-label="Decrease quantity"
                  >
                    −
                  </button>

                  <span id="product-quantity" aria-live="polite">
                    {quantity}
                  </span>

                  <button
                    type="button"
                    onClick={increaseQuantity}
                    disabled={quantity >= Number(product.stock)}
                    aria-label="Increase quantity"
                  >
                    +
                  </button>
                </div>

                <span className="product-quantity-limit">
                  Maximum {product.stock} available
                </span>
              </div>
            )}

            {error && (
              <div className="alert alert-danger mt-3" role="alert">
                {error}
              </div>
            )}

            {cartMessage && (
              <div className="alert alert-success mt-3" role="status">
                {cartMessage}
              </div>
            )}

            <div className="product-details-actions">
              <button
                type="button"
                className="btn product-add-cart-btn"
                onClick={handleAddToCart}
                disabled={!isInStock || addingToCart}
              >
                {addingToCart
                  ? 'Adding to Cart...'
                  : !isInStock
                    ? 'Out of Stock'
                    : 'Add to Cart'}
              </button>

              {cartMessage && (
                <Link to="/cart" className="btn product-view-cart-btn">
                  View Cart
                </Link>
              )}
            </div>

            {!isAuthenticated && isInStock && (
              <p className="product-login-note">
                You'll need to sign in before adding products to your cart.
              </p>
            )}

            <div className="product-details-trust">
              <div>
                <span>✓</span>
                Quality products
              </div>
              <div>
                <span>✓</span>
                Secure account access
              </div>
              <div>
                <span>✓</span>
                Easy order tracking
              </div>
            </div>
          </div>
        </section>

        <div className="product-details-back">
          <Link to="/products">← Continue shopping</Link>
        </div>
      </div>
    </main>
  )
}

export default ProductDetails
