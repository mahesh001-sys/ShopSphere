
import { Link } from 'react-router-dom'
import './Home.css'

const categories = [
  {
    name: 'Electronics',
    subtitle: 'Smart technology',
    image:
      'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600',
  },
  {
    name: 'Fashion',
    subtitle: 'Style your way',
    image:
      'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600',
  },
  {
    name: 'Footwear',
    subtitle: 'Step up your style',
    image:
      'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600',
  },
  {
    name: 'Accessories',
    subtitle: 'Complete your look',
    image:
      'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600',
  },
]

const products = [
  {
    id: 1,
    name: 'Premium Wireless Headphones',
    category: 'Electronics',
    price: '₹2,499',
    oldPrice: '₹3,499',
    rating: '4.8',
    badge: 'BESTSELLER',
    image:
      'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=700',
  },
  {
    id: 2,
    name: 'Classic Everyday Sneakers',
    category: 'Footwear',
    price: '₹1,899',
    oldPrice: '₹2,499',
    rating: '4.7',
    badge: 'POPULAR',
    image:
      'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=700',
  },
  {
    id: 3,
    name: 'Minimalist Classic Watch',
    category: 'Accessories',
    price: '₹3,299',
    oldPrice: '₹4,499',
    rating: '4.9',
    badge: 'TRENDING',
    image:
      'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=700',
  },
  {
    id: 4,
    name: 'Modern Everyday Backpack',
    category: 'Accessories',
    price: '₹1,599',
    oldPrice: '₹2,199',
    rating: '4.6',
    badge: 'NEW',
    image:
      'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=700',
  },
]

function Home() {
  return (
    <main className="home-page">
      {/* Announcement bar */}
      <div className="announcement-bar">
        <div className="container text-center">
          <span>✦</span> Welcome to ShopSphere — Discover products you'll love
          <span>✦</span>
        </div>
      </div>

      {/* Hero section */}
      <section className="home-hero">
        <div className="container">
          <div className="row align-items-center g-5">
            <div className="col-lg-6">
              <span className="hero-eyebrow">
                YOUR WORLD. YOUR STYLE.
              </span>

              <h1 className="hero-title">
                Shopping made
                <span> extraordinary.</span>
              </h1>

              <p className="hero-description">
                Discover exceptional products, explore exciting collections
                and enjoy a smarter way to shop. Everything you love, all in
                one place.
              </p>

              <div className="d-flex flex-wrap gap-3 mt-4">
                <Link to="/products" className="btn hero-primary-btn">
                  Explore Collection <span>→</span>
                </Link>

                <Link to="/products" className="btn hero-secondary-btn">
                  Discover More
                </Link>
              </div>

              <div className="hero-trust mt-5">
                <div>
                  <strong>Quality</strong>
                  <span>Curated products</span>
                </div>
                <div>
                  <strong>Secure</strong>
                  <span>Safe shopping</span>
                </div>
                <div>
                  <strong>Easy</strong>
                  <span>Simple experience</span>
                </div>
              </div>
            </div>

            <div className="col-lg-6">
              <div className="hero-image-wrapper">
                <img
                  src="https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=1200"
                  alt="Modern fashion and shopping collection"
                  className="hero-image"
                />

                <div className="hero-floating-card">
                  <span className="floating-icon">✦</span>
                  <div>
                    <strong>Find your favourites</strong>
                    <span>Explore our collections</span>
                  </div>
                </div>

                <div className="hero-image-label">
                  <span>SHOP SMART.</span>
                  <span>LIVE BETTER.</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Benefits */}
      <section className="benefits-section">
        <div className="container">
          <div className="row g-4">
            <div className="col-6 col-lg-3">
              <div className="benefit-item">
                <span className="benefit-icon">🚚</span>
                <div>
                  <strong>Fast Delivery</strong>
                  <p>Convenient delivery</p>
                </div>
              </div>
            </div>

            <div className="col-6 col-lg-3">
              <div className="benefit-item">
                <span className="benefit-icon">🔒</span>
                <div>
                  <strong>Secure Shopping</strong>
                  <p>Protected accounts</p>
                </div>
              </div>
            </div>

            <div className="col-6 col-lg-3">
              <div className="benefit-item">
                <span className="benefit-icon">💎</span>
                <div>
                  <strong>Quality Products</strong>
                  <p>Carefully selected</p>
                </div>
              </div>
            </div>

            <div className="col-6 col-lg-3">
              <div className="benefit-item">
                <span className="benefit-icon">💬</span>
                <div>
                  <strong>Customer Support</strong>
                  <p>Here to help</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Categories */}
      <section className="home-section">
        <div className="container">
          <div className="section-heading-row">
            <div>
              <span className="section-eyebrow">EXPLORE THE COLLECTION</span>
              <h2>Shop by category</h2>
              <p>Find something perfect for every part of your life.</p>
            </div>

            <Link to="/products" className="section-link">
              View all categories →
            </Link>
          </div>

          <div className="row g-4">
            {categories.map((category) => (
              <div className="col-6 col-lg-3" key={category.name}>
                <Link
                  to="/products"
                  className="category-card"
                  aria-label={`Explore ${category.name}`}
                >
                  <img src={category.image} alt={category.name} />

                  <div className="category-overlay">
                    <span>{category.subtitle}</span>
                    <h3>{category.name}</h3>
                    <span className="category-arrow">↗</span>
                  </div>
                </Link>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Featured products */}
      <section className="home-section featured-section">
        <div className="container">
          <div className="section-heading-row">
            <div>
              <span className="section-eyebrow">HANDPICKED FOR YOU</span>
              <h2>Featured products</h2>
              <p>Explore some of our favourite picks.</p>
            </div>

            <Link to="/products" className="section-link">
              Explore all products →
            </Link>
          </div>

          <div className="row g-4">
            {products.map((product) => (
              <div className="col-6 col-lg-3" key={product.id}>
                <article className="home-product-card">
                  <Link
                    to="/products"
                    className="home-product-image"
                    aria-label={`Explore ${product.name}`}
                  >
                    <img src={product.image} alt={product.name} />
                    <span className="product-badge">{product.badge}</span>
                  </Link>

                  <div className="home-product-info">
                    <span className="home-product-category">
                      {product.category}
                    </span>

                    <h3>
                      <Link to="/products">{product.name}</Link>
                    </h3>

                    <div className="product-rating">
                      <span>★</span> {product.rating}
                    </div>

                    <div className="product-price-row">
                      <strong>{product.price}</strong>
                      <del>{product.oldPrice}</del>
                    </div>

                    <Link
                      to="/products"
                      className="product-explore-link"
                    >
                      Explore product →
                    </Link>
                  </div>
                </article>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Promotional banner */}
      <section className="home-promo-section">
        <div className="container">
          <div className="home-promo">
            <div>
              <span className="section-eyebrow">THE SHOPSPHERE EXPERIENCE</span>
              <h2>Great finds. Better experiences.</h2>
              <p>
                Explore our collection and find products that fit your style,
                needs and everyday life.
              </p>

              <Link to="/products" className="btn promo-btn">
                Start Shopping →
              </Link>
            </div>

            <div className="promo-decoration" aria-hidden="true">
              <span>SHOP</span>
              <strong>YOUR</strong>
              <span>WORLD.</span>
            </div>
          </div>
        </div>
      </section>
    </main>
  )
}

export default Home
