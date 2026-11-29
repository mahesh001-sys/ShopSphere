
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import api from '../../services/api'
import './Products.css'

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function Products() {
  const [products, setProducts] = useState([])
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let ignore = false

    async function loadInitialProducts() {
      try {
        const response = await api.get('/products/active')

        if (!ignore) {
          const productList = Array.isArray(response.data)
            ? response.data
            : []

          setProducts(
            productList.filter((product) => product.active !== false),
          )
        }
      } catch (err) {
        if (!ignore) {
          setError(
            err.message || 'Unable to load products. Please try again.',
          )
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadInitialProducts()

    return () => {
      ignore = true
    }
  }, [])

  const fetchProducts = async (searchTerm = '') => {
    setLoading(true)
    setError('')

    try {
      const endpoint = searchTerm.trim()
        ? `/products/search?name=${encodeURIComponent(searchTerm.trim())}`
        : '/products/active'

      const response = await api.get(endpoint)

      const productList = Array.isArray(response.data)
        ? response.data
        : []

      setProducts(
        productList.filter((product) => product.active !== false),
      )
    } catch (err) {
      setError(err.message || 'Unable to load products. Please try again.')
      setProducts([])
    } finally {
      setLoading(false)
    }
  }

  const handleSearch = (event) => {
    event.preventDefault()
    fetchProducts(search)
  }

  const handleReset = () => {
    setSearch('')
    fetchProducts()
  }

  return (
    <main className="products-page">
      <section className="products-hero">
        <div className="container">
          <span className="products-eyebrow">DISCOVER YOUR STYLE</span>
          <h1>Explore our collection.</h1>
          <p>
            Find exceptional products selected to make everyday life better.
          </p>
        </div>
      </section>

      <section className="container products-section">
        <div className="products-toolbar">
          <div>
            <h2>All Products</h2>
            <p>Discover something you'll love.</p>
          </div>

          <form className="products-search" onSubmit={handleSearch}>
            <input
              type="search"
              className="form-control"
              placeholder="Search products..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              aria-label="Search products"
            />

            <button type="submit" className="btn btn-primary">
              Search
            </button>
          </form>
        </div>

        {!loading && !error && (
          <p className="products-count">
            Showing {products.length}{' '}
            {products.length === 1 ? 'product' : 'products'}
          </p>
        )}

        {loading && (
          <div className="products-message">
            <div className="spinner-border text-primary" role="status">
              <span className="visually-hidden">Loading products...</span>
            </div>
            <p>Loading our collection...</p>
          </div>
        )}

        {!loading && error && (
          <div className="products-message">
            <div className="alert alert-danger" role="alert">
              {error}
            </div>

            <button
              type="button"
              className="btn btn-outline-primary"
              onClick={() => fetchProducts(search)}
            >
              Try Again
            </button>
          </div>
        )}

        {!loading && !error && products.length === 0 && (
          <div className="products-empty">
            <div className="products-empty-icon">⌕</div>
            <h3>No products found</h3>
            <p>Try another search or explore our complete collection.</p>

            <button
              type="button"
              className="btn btn-primary"
              onClick={handleReset}
            >
              View All Products
            </button>
          </div>
        )}

        {!loading && !error && products.length > 0 && (
          <div className="row g-4">
            {products.map((product) => (
              <div
                className="col-12 col-sm-6 col-lg-4 col-xl-3"
                key={product.id}
              >
                <Link
                  to={`/products/${product.id}`}
                  className="catalog-product-link"
                  aria-label={`View ${product.name} details`}
                >
                  <article className="catalog-product-card">
                    <div className="catalog-product-image">
                      {product.imageUrl ? (
                        <img
                          src={product.imageUrl}
                          alt={product.name}
                          loading="lazy"
                          onError={(event) => {
                            event.currentTarget.style.display = 'none'
                          }}
                        />
                      ) : (
                        <span className="product-image-placeholder">✦</span>
                      )}

                      <span
                        className={`product-stock ${
                          product.stock > 0 ? 'in-stock' : 'out-stock'
                        }`}
                      >
                        {product.stock > 0 ? 'In Stock' : 'Out of Stock'}
                      </span>
                    </div>

                    <div className="catalog-product-details">
                      <h3>{product.name}</h3>

                      <p className="catalog-product-description">
                        {product.description ||
                          'Discover this product from ShopSphere.'}
                      </p>

                      <div className="catalog-product-bottom">
                        <span className="catalog-product-price">
                          {currencyFormatter.format(Number(product.price))}
                        </span>

                        <span className="catalog-product-quantity">
                          {product.stock > 0
                            ? `${product.stock} available`
                            : 'Currently unavailable'}
                        </span>
                      </div>

                      <span className="catalog-product-view">
                        View Details <span aria-hidden="true">→</span>
                      </span>
                    </div>
                  </article>
                </Link>
              </div>
            ))}
          </div>
        )}
      </section>
    </main>
  )
}

export default Products
