import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';
import NotificationModal from '../components/NotificationModal';

const ProductDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [addingToCart, setAddingToCart] = useState(false);
  const [reviews, setReviews] = useState([]);
  const [loadingReviews, setLoadingReviews] = useState(false);
  const [wishlisting, setWishlisting] = useState(false);
  const [notification, setNotification] = useState(null);

  useEffect(() => {
    const fetchProduct = async () => {
      setLoading(true);
      setError(null);
      try {
        const res = await api.get(`/catalog/products/${id}`);
        setProduct(res.data.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to fetch product details.');
      } finally {
        setLoading(false);
      }
    };
    if (id) {
      fetchProduct();
      fetchReviews();
    }
  }, [id]);

  const fetchReviews = async () => {
    setLoadingReviews(true);
    try {
      const res = await api.get(`/catalog/products/${id}/reviews`);
      setReviews(res.data.data || []);
    } catch (err) {
      console.error('Failed to fetch reviews:', err);
    } finally {
      setLoadingReviews(false);
    }
  };

  const handleDecrease = () => {
    if (quantity > 1) setQuantity(q => q - 1);
  };

  const handleIncrease = () => {
    if (product && quantity < product.stockQuantity) {
      setQuantity(q => q + 1);
    }
  };

  const handleAddToCart = async () => {
    if (!localStorage.getItem('token')) {
      navigate('/login');
      return;
    }
    
    if (!product || !product.id) {
      setNotification('Error: Product ID is missing.');
      return;
    }
    
    setAddingToCart(true);
    try {
      await api.post('/orders/cart', {
        productId: product.id,
        quantity: quantity
      });
      setNotification('Added to cart successfully!');
    } catch (err) {
      console.error('Add to Cart Error:', err);
      setNotification(err.response?.data?.message || 'Failed to add to cart.');
    } finally {
      setAddingToCart(false);
    }
  };

  const handleWishlistToggle = async () => {
    if (!localStorage.getItem('token')) {
      navigate('/login');
      return;
    }
    
    setWishlisting(true);
    try {
      await api.post('/catalog/wishlist', {
        productId: product.id
      });
      setNotification('Product updated in your wishlist!');
    } catch (err) {
      setNotification(err.response?.data?.message || 'Failed to update wishlist.');
    } finally {
      setWishlisting(false);
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content" style={{ textAlign: 'center' }}>
          <h2>Loading product...</h2>
        </main>
      </div>
    );
  }

  if (error || !product) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content">
          <div className="alert alert-error">{error || 'Product not found.'}</div>
        </main>
      </div>
    );
  }

  const outOfStock = product.stockQuantity <= 0;

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <div className="product-details-layout">
          <div className="pd-image-section">
            <img 
              src={product.imageUrl || 'https://placehold.co/500x500?text=No+Image'} 
              alt={product.name} 
              className="pd-image"
              onError={(e) => { e.target.src = 'https://placehold.co/500x500?text=No+Image' }}
            />
          </div>
          
          <div className="pd-info-section">
            <h1 className="pd-name">{product.name}</h1>
            <p className="pd-desc">{product.description}</p>
            <div className="pd-price-container" style={{display: 'flex', alignItems: 'center', gap: '1rem', margin: '1rem 0'}}>
              <span className="pd-price" style={{fontSize: '2rem', fontWeight: 'bold'}}>{product.price?.toFixed(2)}</span>
              {product.originalPrice && product.originalPrice > product.price && (
                <>
                  <span className="pd-original-price" style={{textDecoration: 'line-through', color: 'gray', fontSize: '1.2rem'}}>{product.originalPrice?.toFixed(2)}</span>
                  <span className="pd-discount" style={{color: 'green', fontSize: '1rem', fontWeight: 'bold'}}>({Math.round((1 - product.price/product.originalPrice)*100)}% OFF)</span>
                </>
              )}
            </div>
            
            <div className={`pd-stock ${outOfStock ? 'text-error' : 'text-success'}`}>
              {outOfStock ? 'Out of Stock' : `In Stock (${product.stockQuantity} available)`}
            </div>

            <div className="pd-actions" style={{ display: 'flex', gap: '10px' }}>
              <div className="pd-quantity-selector">
                <button 
                  className="btn-qty" 
                  onClick={handleDecrease}
                  disabled={quantity <= 1 || outOfStock}
                >-</button>
                <span className="qty-display">{quantity}</span>
                <button 
                  className="btn-qty" 
                  onClick={handleIncrease}
                  disabled={quantity >= product.stockQuantity || outOfStock}
                >+</button>
              </div>

              <button 
                className="btn btn-pd-add" 
                onClick={handleAddToCart}
                disabled={outOfStock || addingToCart}
                style={{ flex: 1 }}
              >
                {addingToCart ? 'Adding...' : (outOfStock ? 'Out of Stock' : 'Add to Cart')}
              </button>

              <button 
                className="btn btn-outline" 
                onClick={handleWishlistToggle}
                disabled={wishlisting}
                style={{ minWidth: '50px', display: 'flex', alignItems: 'center', justifyContent: 'center' }}
              >
                {wishlisting ? '...' : '❤'}
              </button>
            </div>
          </div>
        </div>

        {/* Reviews Section */}
        <div className="pd-reviews-section" style={{ marginTop: '4rem' }}>
          <h2 style={{ borderBottom: '2px solid #eee', paddingBottom: '1rem', marginBottom: '2rem' }}>Customer Reviews</h2>
          
          {loadingReviews ? (
            <p>Loading reviews...</p>
          ) : reviews.length === 0 ? (
            <div className="empty-reviews" style={{ textAlign: 'center', padding: '3rem', backgroundColor: '#f9f9f9', borderRadius: '12px' }}>
              <p style={{ color: '#666', fontSize: '1.1rem' }}>No reviews yet. Be the first to review this product!</p>
            </div>
          ) : (
            <div className="reviews-list" style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              {reviews.map(review => (
                <div key={review.id} className="review-card" style={{ padding: '1.5rem', border: '1px solid #eee', borderRadius: '12px', backgroundColor: '#fff' }}>
                  <div className="review-header" style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                    <div className="reviewer-info">
                      <strong style={{ fontSize: '1.1rem' }}>{review.userName || 'Anonymous User'}</strong>
                      <div className="review-stars" style={{ color: '#ffc107', marginTop: '0.25rem' }}>
                        {'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}
                      </div>
                    </div>
                    <span className="review-date" style={{ color: '#999', fontSize: '0.9rem' }}>
                      {new Date(review.createdAt).toLocaleDateString()}
                    </span>
                  </div>
                  <p className="review-comment" style={{ color: '#444', lineHeight: '1.6', margin: 0 }}>
                    {review.comment}
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>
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

export default ProductDetails;
