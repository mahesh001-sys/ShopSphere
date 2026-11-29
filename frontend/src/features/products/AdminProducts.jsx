
import { useCallback, useEffect, useMemo, useState } from 'react'
import api from '../../services/api'
import './AdminProducts.css'

const initialForm = {
  name: '',
  description: '',
  price: '',
  stock: '',
  imageUrl: '',
  active: true,
}

const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function AdminProducts() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [deletingId, setDeletingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(initialForm)

  // Used when refreshing products after creating, updating or deleting.
  const loadProducts = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/products')

      setProducts(
        Array.isArray(response?.data) ? response.data : [],
      )
    } catch (err) {
      setError(err.message || 'Unable to load products.')
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial product loading.
  // State updates happen after the asynchronous request completes.
  useEffect(() => {
    let isActive = true

    async function fetchProducts() {
      try {
        const response = await api.get('/products')

        if (isActive) {
          setProducts(
            Array.isArray(response?.data) ? response.data : [],
          )
        }
      } catch (err) {
        if (isActive) {
          setError(err.message || 'Unable to load products.')
        }
      } finally {
        if (isActive) {
          setLoading(false)
        }
      }
    }

    fetchProducts()

    return () => {
      isActive = false
    }
  }, [])

  const filteredProducts = useMemo(() => {
    const term = search.trim().toLowerCase()

    if (!term) {
      return products
    }

    return products.filter((product) =>
      product.name?.toLowerCase().includes(term),
    )
  }, [products, search])

  const activeCount = products.filter(
    (product) => product.active === true,
  ).length

  const inactiveCount = products.length - activeCount

  const resetForm = () => {
    setForm(initialForm)
    setEditingId(null)
    setShowForm(false)
  }

  const openAddForm = () => {
    setSuccess('')
    setError('')
    setForm(initialForm)
    setEditingId(null)
    setShowForm(true)
  }

  const openEditForm = (product) => {
    setSuccess('')
    setError('')
    setEditingId(product.id)

    setForm({
      name: product.name || '',
      description: product.description || '',
      price: String(product.price ?? ''),
      stock: String(product.stock ?? ''),
      imageUrl: product.imageUrl || '',
      active: product.active ?? true,
    })

    setShowForm(true)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const handleChange = (event) => {
    const { name, value, type, checked } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (saving) {
      return
    }

    setError('')
    setSuccess('')

    const name = form.name.trim()
    const description = form.description.trim()
    const imageUrl = form.imageUrl.trim()
    const price = Number(form.price)
    const stock = Number(form.stock)

    if (!name) {
      setError('Product name is required.')
      return
    }

    if (name.length > 150) {
      setError('Product name cannot exceed 150 characters.')
      return
    }

    if (description.length > 2000) {
      setError('Description cannot exceed 2000 characters.')
      return
    }

    if (
      !Number.isFinite(price) ||
      price <= 0 ||
      price > 99999999.99
    ) {
      setError('Enter a valid price between ₹0.01 and ₹99,999,999.99.')
      return
    }

    if (
      !Number.isSafeInteger(stock) ||
      stock < 0 ||
      stock > 2147483647
    ) {
      setError('Stock must be a valid non-negative whole number.')
      return
    }

    if (imageUrl.length > 500) {
      setError('Image URL cannot exceed 500 characters.')
      return
    }

    const payload = {
      name,
      description,
      price,
      stock,
      imageUrl,
      active: form.active,
    }

    setSaving(true)

    try {
      if (editingId !== null) {
        await api.put(`/products/${editingId}`, payload)
        setSuccess('Product updated successfully.')
      } else {
        await api.post('/products', payload)
        setSuccess('Product created successfully.')
      }

      resetForm()
      await loadProducts()
    } catch (err) {
      setError(err.message || 'Unable to save the product.')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (product) => {
    if (deletingId !== null || saving) {
      return
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete "${product.name}"? This action cannot be undone.`,
    )

    if (!confirmed) {
      return
    }

    setError('')
    setSuccess('')
    setDeletingId(product.id)

    try {
      await api.delete(`/products/${product.id}`)

      setSuccess(`"${product.name}" was deleted successfully.`)
      await loadProducts()
    } catch (err) {
      setError(err.message || 'Unable to delete the product.')
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <main className="admin-products-page">
      <div className="admin-products-container">
        <header className="admin-products-header">
          <div>
            <span className="admin-products-eyebrow">
              STORE MANAGEMENT
            </span>

            <h1>Product Management</h1>

            <p>
              Create, update and manage your ShopSphere product catalogue.
            </p>
          </div>

          <button
            type="button"
            className="admin-add-product-btn"
            onClick={openAddForm}
            disabled={saving || deletingId !== null}
          >
            <span aria-hidden="true">＋</span> Add Product
          </button>
        </header>

        <section className="admin-product-stats">
          <article className="admin-product-stat">
            <span>Total Products</span>
            <strong>{products.length}</strong>
          </article>

          <article className="admin-product-stat">
            <span>Active Products</span>
            <strong>{activeCount}</strong>
          </article>

          <article className="admin-product-stat">
            <span>Inactive Products</span>
            <strong>{inactiveCount}</strong>
          </article>
        </section>

        {error && (
          <div
            className="admin-product-alert alert alert-danger"
            role="alert"
          >
            {error}
          </div>
        )}

        {success && (
          <div
            className="admin-product-alert alert alert-success"
            role="status"
          >
            {success}
          </div>
        )}

        {showForm && (
          <section className="admin-product-form-panel">
            <div className="admin-product-form-header">
              <div>
                <span className="admin-products-eyebrow">
                  PRODUCT DETAILS
                </span>

                <h2>
                  {editingId !== null ? 'Edit Product' : 'Add New Product'}
                </h2>
              </div>

              <button
                type="button"
                className="admin-form-close"
                onClick={resetForm}
                aria-label="Close product form"
                disabled={saving}
              >
                ×
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="admin-product-form-grid">
                <div className="admin-product-field">
                  <label htmlFor="product-name">Product Name *</label>

                  <input
                    id="product-name"
                    name="name"
                    type="text"
                    value={form.name}
                    onChange={handleChange}
                    maxLength={150}
                    placeholder="Enter product name"
                    required
                    disabled={saving}
                  />
                </div>

                <div className="admin-product-field">
                  <label htmlFor="product-price">Price (₹) *</label>

                  <input
                    id="product-price"
                    name="price"
                    type="number"
                    min="0.01"
                    max="99999999.99"
                    step="0.01"
                    value={form.price}
                    onChange={handleChange}
                    placeholder="Enter price"
                    required
                    disabled={saving}
                  />
                </div>

                <div className="admin-product-field">
                  <label htmlFor="product-stock">Stock Quantity *</label>

                  <input
                    id="product-stock"
                    name="stock"
                    type="number"
                    min="0"
                    max="2147483647"
                    step="1"
                    value={form.stock}
                    onChange={handleChange}
                    placeholder="Enter stock quantity"
                    required
                    disabled={saving}
                  />
                </div>

                <div className="admin-product-field">
                  <label htmlFor="product-image">Image URL</label>

                  <input
                    id="product-image"
                    name="imageUrl"
                    type="url"
                    maxLength={500}
                    value={form.imageUrl}
                    onChange={handleChange}
                    placeholder="https://example.com/image.jpg"
                    disabled={saving}
                  />
                </div>

                <div className="admin-product-field admin-product-description">
                  <label htmlFor="product-description">Description</label>

                  <textarea
                    id="product-description"
                    name="description"
                    rows={4}
                    maxLength={2000}
                    value={form.description}
                    onChange={handleChange}
                    placeholder="Describe your product..."
                    disabled={saving}
                  />
                </div>
              </div>

              <label className="admin-product-active-toggle">
                <input
                  type="checkbox"
                  name="active"
                  checked={form.active}
                  onChange={handleChange}
                  disabled={saving}
                />

                <span>
                  Product is active and available in the store
                </span>
              </label>

              <div className="admin-product-form-actions">
                <button
                  type="button"
                  className="admin-product-cancel-btn"
                  onClick={resetForm}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="admin-add-product-btn"
                  disabled={saving}
                >
                  {saving
                    ? 'Saving...'
                    : editingId !== null
                      ? 'Save Changes'
                      : 'Create Product'}
                </button>
              </div>
            </form>
          </section>
        )}

        <section className="admin-product-list-panel">
          <div className="admin-product-list-header">
            <div>
              <h2>All Products</h2>

              <p>
                Manage products currently stored in your catalogue.
              </p>
            </div>

            <div className="admin-product-search">
              <span aria-hidden="true">⌕</span>

              <input
                type="search"
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                placeholder="Search products..."
                aria-label="Search products"
              />
            </div>
          </div>

          {loading ? (
            <div className="admin-products-loading">
              <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">
                  Loading...
                </span>
              </div>

              <p>Loading products...</p>
            </div>
          ) : filteredProducts.length === 0 ? (
            <div className="admin-products-empty">
              <span aria-hidden="true">📦</span>

              <h3>
                {search ? 'No matching products' : 'No products yet'}
              </h3>

              <p>
                {search
                  ? 'Try another product name.'
                  : 'Add your first product to get started.'}
              </p>

              {!search && (
                <button
                  type="button"
                  className="admin-add-product-btn"
                  onClick={openAddForm}
                >
                  Add First Product
                </button>
              )}
            </div>
          ) : (
            <div className="admin-products-table-wrapper">
              <table className="admin-products-table">
                <thead>
                  <tr>
                    <th>Product</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredProducts.map((product) => (
                    <tr key={product.id}>
                      <td>
                        <div className="admin-product-identity">
                          {product.imageUrl ? (
                            <img
                              src={product.imageUrl}
                              alt={product.name || 'Product'}
                              className="admin-product-image"
                              onError={(event) => {
                                event.currentTarget.style.display = 'none'
                              }}
                            />
                          ) : (
                            <div className="admin-product-image-placeholder">
                              📦
                            </div>
                          )}

                          <div>
                            <strong>{product.name}</strong>
                            <span>Product #{product.id}</span>
                          </div>
                        </div>
                      </td>

                      <td className="admin-product-price">
                        {currencyFormatter.format(
                          Number(product.price) || 0,
                        )}
                      </td>

                      <td>
                        <span
                          className={
                            Number(product.stock) > 0
                              ? 'admin-stock-available'
                              : 'admin-stock-empty'
                          }
                        >
                          {product.stock} units
                        </span>
                      </td>

                      <td>
                        <span
                          className={
                            product.active
                              ? 'admin-product-status active'
                              : 'admin-product-status inactive'
                          }
                        >
                          {product.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>

                      <td>
                        <div className="admin-product-actions">
                          <button
                            type="button"
                            className="admin-edit-btn"
                            onClick={() => openEditForm(product)}
                            aria-label={`Edit ${product.name}`}
                            disabled={
                              saving ||
                              deletingId !== null
                            }
                          >
                            Edit
                          </button>

                          <button
                            type="button"
                            className="admin-delete-btn"
                            onClick={() => handleDelete(product)}
                            aria-label={`Delete ${product.name}`}
                            disabled={
                              saving ||
                              deletingId !== null
                            }
                          >
                            {deletingId === product.id
                              ? 'Deleting...'
                              : 'Delete'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default AdminProducts
