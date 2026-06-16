import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../services/api';
import NotificationModal from './NotificationModal';

const ProductCard = ({ product }) => {
  const [loading, setLoading] = useState(false);
  const [wishlisting, setWishlisting] = useState(false);
  const [isWishlisted, setIsWishlisted] = useState(false); // Ideally passed from parent if known
  const [notification, setNotification] = useState(null);
  const navigate = useNavigate();

  const handleAddToCart = async (e) => {
    e.preventDefault();
    e.stopPropagation();  // It stops the event from reaching ancestor elements.

    // Check if user is logged in
    if (!localStorage.getItem('token')) {
      navigate('/login');
      return;
    }

    if (!product || !product.id) {
      setNotification('Error: Product ID is missing.');
      return;
    }

    setLoading(true);
    try {
      await api.post('/orders/cart', {
        productId: product.id,
        quantity: 1
      });
      setNotification('Added to cart!');
    } catch (error) {
      console.error('Add to Cart Error:', error);
      const errorMsg = error.response?.data?.message || 'Failed to add to cart. Please try again.';
      setNotification(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const handleWishlistToggle = async (e) => {
    e.preventDefault();
    e.stopPropagation();

    if (!localStorage.getItem('token')) {
      navigate('/login');
      return;
    }

    setWishlisting(true);
    try {
      await api.post('/catalog/wishlist', {
        productId: product.id
      });
      setIsWishlisted(!isWishlisted);
      setNotification(isWishlisted ? 'Removed from wishlist' : 'Added to wishlist');
    } catch (error) {
      console.error('Wishlist error:', error);
    } finally {
      setWishlisting(false);
    }
  };

  return (
    <div className="product-card">
      <Link 
        to={product?.id ? `/product/${product.id}` : '#'} 
        className="product-link"
        onClick={(e) => { if(!product?.id) e.preventDefault(); }}
      >
        <div className="product-image-container">
          <img
            src={product.imageUrl || 'https://placehold.co/200x200?text=No+Image'}
            alt={product.name}
            className="product-image"
            onError={(e) => { e.target.src = 'https://placehold.co/200x200?text=No+Image' }}
          />
          <button
            className={`wishlist-btn ${isWishlisted ? 'active' : ''}`}
            onClick={handleWishlistToggle}
          >
            {isWishlisted ? '❤' : '♡'}
          </button>
        </div>
        <div className="product-info">
          <div className="product-category">{product.categoryName || 'General'}</div>
          <h3 className="product-name">{product.name}</h3>
          <div className="product-price-row">
            {product.originalPrice && product.originalPrice > product.price ? (
              <>
                <span className="product-price">{product.price?.toFixed(2)}</span>
                <span className="product-original-price" style={{ textDecoration: 'line-through', color: 'gray', fontSize: '0.9em' }}>{product.originalPrice?.toFixed(2)}</span>
                <span className="product-discount" style={{ color: 'green', fontSize: '0.85em', fontWeight: 'bold' }}>({Math.round((1 - product.price / product.originalPrice) * 100)}% OFF)</span>
              </>
            ) : (
              <span className="product-price">{product.price?.toFixed(2)}</span>
            )}
          </div>
        </div>
      </Link>
      <div className="product-actions">
        <button
          className="btn-add-cart"
          onClick={handleAddToCart}
          disabled={loading || product.stockQuantity <= 0}
        >
          {loading ? 'Adding...' : (product.stockQuantity > 0 ? 'Add to Cart' : 'Out of Stock')}
        </button>
      </div>
      {notification && (
        <NotificationModal
          message={notification}
          onClose={() => setNotification(null)}
        />
      )}
    </div>
  );
};

export default ProductCard;
