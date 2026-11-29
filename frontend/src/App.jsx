
import { Navigate, Route, Routes, Link } from 'react-router-dom'

import Navbar from './components/Navbar'
import Footer from './components/Footer'
import AdminRoute from './components/AdminRoute'

import Home from './pages/Home'

import Products from './features/products/Products'
import ProductDetails from './features/products/ProductDetails'
import AdminProducts from './features/products/AdminProducts'

import Cart from './features/cart/Cart'
import Checkout from './features/cart/Checkout'

import Orders from './features/orders/Orders'
import AdminOrders from './features/orders/AdminOrders'

import Login from './features/auth/Login'
import Register from './features/auth/Register'

import AdminDashboard from './features/admin/AdminDashboard'
import AdminCategories from './features/categories/AdminCategories'
import AdminPayments from './features/payments/AdminPayments'

function NotFound() {
  return (
    <main className="page-container section-padding text-center">
      <h1>404 - Page Not Found</h1>
      <p>The page you are looking for does not exist.</p>
      <Link to="/" className="btn btn-primary">
        Back to Home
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
        <Route path="/checkout" element={<Checkout />} />
        <Route path="/orders" element={<Orders />} />

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/admin"
          element={
            <AdminRoute>
              <AdminDashboard />
            </AdminRoute>
          }
        />

        <Route
          path="/admin/products"
          element={
            <AdminRoute>
              <AdminProducts />
            </AdminRoute>
          }
        />

        <Route
          path="/admin/categories"
          element={
            <AdminRoute>
              <AdminCategories />
            </AdminRoute>
          }
        />

        <Route
          path="/admin/orders"
          element={
            <AdminRoute>
              <AdminOrders />
            </AdminRoute>
          }
        />

        <Route
          path="/admin/payments"
          element={
            <AdminRoute>
              <AdminPayments />
            </AdminRoute>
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
