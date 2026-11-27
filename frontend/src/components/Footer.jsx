
import { Link } from 'react-router-dom'
import './Footer.css'

const CURRENT_YEAR = new Date().getFullYear()

function Footer() {
  return (
    <footer className="site-footer">
      <div className="container">
        <div className="row g-4 py-5">
          <div className="col-lg-4 col-md-6">
            <Link to="/" className="footer-brand">
              <span>Shop</span>Sphere.
            </Link>

            <p className="footer-description mt-3">
              Discover exceptional products and enjoy a smarter,
              simpler shopping experience with ShopSphere.
            </p>

            <div className="footer-socials">
              <a href="https://www.instagram.com/" target="_blank" rel="noreferrer" aria-label="Instagram">Instagram</a>
              <a href="https://www.linkedin.com/" target="_blank" rel="noreferrer" aria-label="LinkedIn">LinkedIn</a>
              <a href="https://www.facebook.com/" target="_blank" rel="noreferrer" aria-label="Facebook">Facebook</a>
            </div>
          </div>

          <div className="col-6 col-lg-2 col-md-6">
            <h3 className="footer-heading">Explore</h3>
            <ul className="footer-links">
              <li><Link to="/">Home</Link></li>
              <li><Link to="/products">Shop Products</Link></li>
              <li><Link to="/cart">Shopping Cart</Link></li>
              <li><Link to="/orders">My Orders</Link></li>
            </ul>
          </div>

          <div className="col-6 col-lg-2 col-md-6">
            <h3 className="footer-heading">Account</h3>
            <ul className="footer-links">
              <li><Link to="/login">Login</Link></li>
              <li><Link to="/register">Register</Link></li>
              <li><Link to="/orders">Order Tracking</Link></li>
            </ul>
          </div>

          <div className="col-lg-4 col-md-6">
            <h3 className="footer-heading">Shop with confidence</h3>
            <p className="footer-description">
              A convenient shopping experience with secure
              account access and easy order management.
            </p>
            <div className="footer-trust">
              <span>🔒 Secure Accounts</span>
              <span>✦ Quality Collections</span>
            </div>
          </div>
        </div>

        <div className="footer-bottom">
          <p>© {CURRENT_YEAR} ShopSphere. All rights reserved.</p>
          <p>Designed with care for a better shopping experience.</p>
        </div>
      </div>
    </footer>
  )
}

export default Footer
