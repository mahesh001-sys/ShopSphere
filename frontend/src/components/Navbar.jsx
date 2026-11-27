
import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'

import { useAuth } from '../context/useAuth'

function Navbar() {
  const [menuOpen, setMenuOpen] = useState(false)
  const { user, isAuthenticated, isAdmin, logout } = useAuth()
  const navigate = useNavigate()

  const closeMenu = () => setMenuOpen(false)

  const handleLogout = () => {
    logout()
    closeMenu()
    navigate('/')
  }

  return (
    <nav className="navbar navbar-expand-lg bg-white border-bottom sticky-top">
      <div className="container py-2">
        <Link
          to="/"
          className="navbar-brand fw-bold fs-3"
          onClick={closeMenu}
        >
          <span className="text-primary">Shop</span>
          <span className="text-dark">Sphere</span>
          <span className="text-primary">.</span>
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          aria-label="Toggle navigation"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen(!menuOpen)}
        >
          <span className="navbar-toggler-icon"></span>
        </button>

        <div className={`collapse navbar-collapse ${menuOpen ? 'show' : ''}`}>
          <ul className="navbar-nav mx-auto gap-lg-3">
            <li className="nav-item">
              <NavLink
                to="/"
                end
                className={({ isActive }) =>
                  `nav-link fw-semibold ${isActive ? 'active text-primary' : ''}`
                }
                onClick={closeMenu}
              >
                Home
              </NavLink>
            </li>

            <li className="nav-item">
              <NavLink
                to="/products"
                className={({ isActive }) =>
                  `nav-link fw-semibold ${isActive ? 'active text-primary' : ''}`
                }
                onClick={closeMenu}
              >
                Shop
              </NavLink>
            </li>

            {isAuthenticated && (
              <li className="nav-item">
                <NavLink
                  to="/orders"
                  className={({ isActive }) =>
                    `nav-link fw-semibold ${isActive ? 'active text-primary' : ''}`
                  }
                  onClick={closeMenu}
                >
                  My Orders
                </NavLink>
              </li>
            )}

            {isAdmin && (
              <li className="nav-item">
                <NavLink
                  to="/admin"
                  className={({ isActive }) =>
                    `nav-link fw-semibold ${isActive ? 'active text-primary' : ''}`
                  }
                  onClick={closeMenu}
                >
                  Admin Dashboard
                </NavLink>
              </li>
            )}
          </ul>

          <div className="d-flex flex-column flex-lg-row align-items-stretch align-items-lg-center gap-2 mt-3 mt-lg-0">
            <Link
              to="/cart"
              className="btn btn-outline-dark rounded-pill px-3"
              onClick={closeMenu}
            >
              🛒 Cart
            </Link>

            {isAuthenticated ? (
              <>
                <span className="text-dark fw-semibold px-2">
                  Hi, {user.fullName}
                </span>

                <button
                  type="button"
                  className="btn btn-outline-danger rounded-pill px-4"
                  onClick={handleLogout}
                >
                  Logout
                </button>
              </>
            ) : (
              <>
                <Link
                  to="/login"
                  className="btn btn-outline-primary rounded-pill px-4"
                  onClick={closeMenu}
                >
                  Login
                </Link>

                <Link
                  to="/register"
                  className="btn btn-primary rounded-pill px-4"
                  onClick={closeMenu}
                >
                  Register
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  )
}

export default Navbar
