import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';
import NotificationModal from '../components/NotificationModal';

const Wishlist = () => {
  const [wishlistItems, setWishlistItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [notification, setNotification] = useState(null);

  useEffect(() => {
    fetchWishlist();
  }, []);

  const fetchWishlist = async () => {
    setLoading(true);
    try {
      const res = await api.get('/catalog/wishlist');
      setWishlistItems(res.data.data || []);
    } catch (err) {
      setError('Failed to fetch wishlist.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleRemove = async (id) => {
    try {
      await api.delete(`/catalog/wishlist/${id}`);
      setWishlistItems(wishlistItems.filter(item => item.id !== id));
    } catch (err) {
      setNotification('Failed to remove item.');
    }
  };

  const handleAddToCart = async (product) => {
    try {
      await api.post('/orders/cart', {
        productId: product.id,
        quantity: 1
      });
      setNotification('Added to cart!');
    } catch (err) {
      setNotification('Failed to add to cart.');
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content" style={{ textAlign: 'center' }}>
          <h2>Loading Wishlist...</h2>
        </main>
      </div>
    );
  }

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <div className="wishlist-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
          <h1 className="home-title" style={{ margin: 0 }}>My Wishlist</h1>
          <Link to="/" className="btn btn-outline">Start Shopping</Link>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        {!loading && wishlistItems.length === 0 ? (
          <div className="empty-state" style={{ textAlign: 'center', padding: '4rem 2rem' }}>
            <p style={{ fontSize: '1.2rem', color: '#666' }}>Your wishlist is empty.</p>
          </div>
        ) : (
          <div className="wishlist-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '2rem' }}>
            {wishlistItems.map(item => {
              const product = item.product;
              if (!product) return null;

              return (
                <div key={item.id} className="product-card wishlist-card" style={{ position: 'relative' }}>
                   <button 
                    className="btn-remove-wishlist"
                    onClick={() => handleRemove(item.id)}
                    style={{ position: 'absolute', top: '10px', right: '10px', zIndex: 10, background: 'rgba(255,255,255,0.8)', border: 'none', borderRadius: '50%', width: '30px', height: '30px', cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '1.2rem', color: '#ff4d4f' }}
                  >
                    &times;
                  </button>
                  <Link to={`/product/${product.id}`} className="product-link">
                    <div className="product-image-container">
                      <img src={product.imageUrl} alt={product.name} className="product-image" />
                    </div>
                    <div className="product-info">
                      <h3 className="product-name">{product.name}</h3>
                      <p className="product-price">${product.price?.toFixed(2)}</p>
                    </div>
                  </Link>
                  <div className="product-actions" style={{ padding: '1rem' }}>
                    <button 
                      className="btn btn-primary" 
                      style={{ width: '100%' }}
                      onClick={() => handleAddToCart(product)}
                      disabled={product.stockQuantity <= 0}
                    >
                      {product.stockQuantity > 0 ? 'Add to Cart' : 'Out of Stock'}
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </main>
      {notification && (
        <NotificationModal 
          message={notification} 
          onClose={() => setNotification(null)} 
        />
      )}
    </div>
  );
};

export default Wishlist;
