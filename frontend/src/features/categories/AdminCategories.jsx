
import { useCallback, useEffect, useMemo, useState } from 'react'
import api from '../../services/api'
import './AdminCategories.css'

const initialForm = {
  name: '',
  description: '',
  active: true,
}

function AdminCategories() {
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [deletingId, setDeletingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(initialForm)

  const loadCategories = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/categories')

      setCategories(
        Array.isArray(response?.data) ? response.data : [],
      )
    } catch (err) {
      setError(err.message || 'Unable to load categories.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let isActive = true

    async function fetchCategories() {
      try {
        const response = await api.get('/categories')

        if (isActive) {
          setCategories(
            Array.isArray(response?.data) ? response.data : [],
          )
        }
      } catch (err) {
        if (isActive) {
          setError(err.message || 'Unable to load categories.')
        }
      } finally {
        if (isActive) {
          setLoading(false)
        }
      }
    }

    fetchCategories()

    return () => {
      isActive = false
    }
  }, [])

  const filteredCategories = useMemo(() => {
    const term = search.trim().toLowerCase()

    if (!term) {
      return categories
    }

    return categories.filter((category) =>
      category.name?.toLowerCase().includes(term),
    )
  }, [categories, search])

  const activeCount = categories.filter(
    (category) => category.active === true,
  ).length

  const inactiveCount = categories.length - activeCount

  const resetForm = () => {
    setForm(initialForm)
    setEditingId(null)
    setShowForm(false)
  }

  const openAddForm = () => {
    setError('')
    setSuccess('')
    setForm(initialForm)
    setEditingId(null)
    setShowForm(true)
  }

  const openEditForm = (category) => {
    setError('')
    setSuccess('')
    setEditingId(category.id)

    setForm({
      name: category.name || '',
      description: category.description || '',
      active: category.active ?? true,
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

    if (saving || deletingId !== null) {
      return
    }

    setError('')
    setSuccess('')

    const name = form.name.trim()
    const description = form.description.trim()

    if (!name) {
      setError('Category name is required.')
      return
    }

    if (name.length > 100) {
      setError('Category name cannot exceed 100 characters.')
      return
    }

    if (description.length > 1000) {
      setError('Description cannot exceed 1000 characters.')
      return
    }

    const payload = {
      name,
      description,
      active: form.active,
    }

    setSaving(true)

    try {
      if (editingId !== null) {
        await api.put(`/categories/${editingId}`, payload)
        setSuccess('Category updated successfully.')
      } else {
        await api.post('/categories', payload)
        setSuccess('Category created successfully.')
      }

      resetForm()
      await loadCategories()
    } catch (err) {
      setError(err.message || 'Unable to save the category.')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (category) => {
    if (saving || deletingId !== null) {
      return
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete "${category.name}"? This action cannot be undone.`,
    )

    if (!confirmed) {
      return
    }

    setError('')
    setSuccess('')
    setDeletingId(category.id)

    try {
      await api.delete(`/categories/${category.id}`)
      setSuccess(`"${category.name}" was deleted successfully.`)
      await loadCategories()
    } catch (err) {
      setError(err.message || 'Unable to delete the category.')
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <main className="admin-categories-page">
      <div className="admin-categories-container">
        <header className="admin-categories-header">
          <div>
            <span className="admin-categories-eyebrow">
              STORE MANAGEMENT
            </span>

            <h1>Category Management</h1>

            <p>
              Organize and manage the categories in your ShopSphere store.
            </p>
          </div>

          <button
            type="button"
            className="admin-category-primary-btn"
            onClick={openAddForm}
            disabled={saving || deletingId !== null}
          >
            <span aria-hidden="true">＋</span> Add Category
          </button>
        </header>

        <section className="admin-category-stats">
          <article className="admin-category-stat">
            <span>Total Categories</span>
            <strong>{categories.length}</strong>
          </article>

          <article className="admin-category-stat">
            <span>Active Categories</span>
            <strong>{activeCount}</strong>
          </article>

          <article className="admin-category-stat">
            <span>Inactive Categories</span>
            <strong>{inactiveCount}</strong>
          </article>
        </section>

        {error && (
          <div
            className="admin-category-alert alert alert-danger"
            role="alert"
          >
            {error}
          </div>
        )}

        {success && (
          <div
            className="admin-category-alert alert alert-success"
            role="status"
          >
            {success}
          </div>
        )}

        {showForm && (
          <section className="admin-category-form-panel">
            <div className="admin-category-form-header">
              <div>
                <span className="admin-categories-eyebrow">
                  CATEGORY DETAILS
                </span>

                <h2>
                  {editingId !== null
                    ? 'Edit Category'
                    : 'Add New Category'}
                </h2>
              </div>

              <button
                type="button"
                className="admin-category-close-btn"
                onClick={resetForm}
                aria-label="Close category form"
                disabled={saving}
              >
                ×
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="admin-category-fields">
                <div className="admin-category-field">
                  <label htmlFor="category-name">
                    Category Name *
                  </label>

                  <input
                    id="category-name"
                    name="name"
                    type="text"
                    value={form.name}
                    onChange={handleChange}
                    maxLength={100}
                    placeholder="Example: Electronics"
                    required
                    disabled={saving}
                  />
                </div>

                <div className="admin-category-field">
                  <label htmlFor="category-description">
                    Description
                  </label>

                  <textarea
                    id="category-description"
                    name="description"
                    rows={4}
                    maxLength={1000}
                    value={form.description}
                    onChange={handleChange}
                    placeholder="Describe this category..."
                    disabled={saving}
                  />
                </div>
              </div>

              <label className="admin-category-active-toggle">
                <input
                  type="checkbox"
                  name="active"
                  checked={form.active}
                  onChange={handleChange}
                  disabled={saving}
                />

                <span>
                  Category is active
                </span>
              </label>

              <div className="admin-category-form-actions">
                <button
                  type="button"
                  className="admin-category-cancel-btn"
                  onClick={resetForm}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="admin-category-primary-btn"
                  disabled={saving}
                >
                  {saving
                    ? 'Saving...'
                    : editingId !== null
                      ? 'Save Changes'
                      : 'Create Category'}
                </button>
              </div>
            </form>
          </section>
        )}

        <section className="admin-category-list-panel">
          <div className="admin-category-list-header">
            <div>
              <h2>All Categories</h2>

              <p>
                Manage the categories stored in your catalogue.
              </p>
            </div>

            <div className="admin-category-search">
              <span aria-hidden="true">⌕</span>

              <input
                type="search"
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                placeholder="Search categories..."
                aria-label="Search categories"
              />
            </div>
          </div>

          {loading ? (
            <div className="admin-categories-loading">
              <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">
                  Loading...
                </span>
              </div>

              <p>Loading categories...</p>
            </div>
          ) : filteredCategories.length === 0 ? (
            <div className="admin-categories-empty">
              <span aria-hidden="true">🗂️</span>

              <h3>
                {search
                  ? 'No matching categories'
                  : 'No categories yet'}
              </h3>

              <p>
                {search
                  ? 'Try another category name.'
                  : 'Create your first category to get started.'}
              </p>

              {!search && (
                <button
                  type="button"
                  className="admin-category-primary-btn"
                  onClick={openAddForm}
                >
                  Add First Category
                </button>
              )}
            </div>
          ) : (
            <div className="admin-categories-table-wrapper">
              <table className="admin-categories-table">
                <thead>
                  <tr>
                    <th>Category</th>
                    <th>Description</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredCategories.map((category) => (
                    <tr key={category.id}>
                      <td>
                        <div className="admin-category-identity">
                          <div className="admin-category-icon">
                            🗂️
                          </div>

                          <div>
                            <strong>{category.name}</strong>
                            <span>Category #{category.id}</span>
                          </div>
                        </div>
                      </td>

                      <td className="admin-category-description-cell">
                        {category.description?.trim() || '—'}
                      </td>

                      <td>
                        <span
                          className={
                            category.active
                              ? 'admin-category-status active'
                              : 'admin-category-status inactive'
                          }
                        >
                          {category.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>

                      <td>
                        <div className="admin-category-actions">
                          <button
                            type="button"
                            className="admin-category-edit-btn"
                            onClick={() => openEditForm(category)}
                            disabled={
                              saving || deletingId !== null
                            }
                            aria-label={`Edit ${category.name}`}
                          >
                            Edit
                          </button>

                          <button
                            type="button"
                            className="admin-category-delete-btn"
                            onClick={() => handleDelete(category)}
                            disabled={
                              saving || deletingId !== null
                            }
                            aria-label={`Delete ${category.name}`}
                          >
                            {deletingId === category.id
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

export default AdminCategories
