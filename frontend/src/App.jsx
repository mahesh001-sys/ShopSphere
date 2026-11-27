
import { Navigate, Route, Routes, Link } from 'react-router-dom'

import Navbar from './components/Navbar'
import Footer from './components/Footer'

import Home from './pages/Home'
import Products from './pages/Products'
import ProductDetails from './pages/ProductDetails'
import Cart from './pages/Cart'
import Login from './pages/Login'
import Register from './pages/Register'

function PlaceholderPage({ title, description }) {
  return (
    <main className="page-container section-padding">
      <h1>{title}</h1>
      <p>{description}</p>
    </main>
  )
}

function NotFound() {
  return (
    <main className="page-container section-padding text-center">
      <h1>404</h1>
      <h2>Page Not Found</h2>
      <p>The page you are looking for does not exist.</p>

      <Link to="/" className="btn btn-primary mt-3">
        Return Home
      </Link>
    </main>
  )
}

function App() {
  return (
    <>
      <Navbar />

      <Routes>
        <Route path="/" element={<Home />} />

        <Route path="/products" element={<Products />} />

        <Route path="/products/:id" element={<ProductDetails />} />

        <Route path="/cart" element={<Cart />} />

        <Route
          path="/orders"
          element={
            <PlaceholderPage
              title="My Orders"
              description="Track and manage your orders."
            />
          }
        />

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/admin"
          element={
            <PlaceholderPage
              title="Admin Dashboard"
              description="Manage your ShopSphere store."
            />
          }
        />

        <Route path="/404" element={<NotFound />} />
        <Route path="*" element={<Navigate to="/404" replace />} />
      </Routes>

      <Footer />
    </>
  )
}

export default App
