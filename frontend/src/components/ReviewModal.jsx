import React, { useState } from 'react';
import api from '../services/api';

const ReviewModal = ({ product, onClose, onSuccess }) => {
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  // Get user name from local storage if available
  const getUserName = () => {
    const token = localStorage.getItem('token');
    if (!token) return 'Anonymous';
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub || payload.email || 'Anonymous';
    } catch (e) {
      return 'Anonymous';
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);

    // Support both 'productId' (from Orders) and 'id' (from Product Details)
    const actualProductId = product.productId || product.id;

    if (!product || !actualProductId) {
      setError('Product ID is missing. Cannot submit review.');
      setSubmitting(false);
      return;
    }

    try {
      await api.post(`/catalog/products/${actualProductId}/reviews`, {
        userName: getUserName(),
        rating,
        comment
      });
      onSuccess();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit review.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content review-modal">
        <div className="modal-header">
          <h3>Rate & Review</h3>
          <button className="btn-close" onClick={onClose}>&times;</button>
        </div>
        
        <div className="review-product-info">
          <img src={product.imageUrl} alt={product.name || product.productName} className="review-product-img" />
          <div>
            <h4>{product.name || product.productName}</h4>
            <p className="text-muted">Share your experience with this product</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="review-form">
          {error && <div className="alert alert-error">{error}</div>}
          
          <div className="form-group">
            <label>Rating</label>
            <div className="star-rating-input">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  type="button"
                  className={`star-btn ${star <= rating ? 'active' : ''}`}
                  onClick={() => setRating(star)}
                >
                  ★
                </button>
              ))}
            </div>
          </div>

          <div className="form-group">
            <label>Comment</label>
            <textarea
              className="form-control"
              rows="4"
              placeholder="What did you like or dislike?"
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              required
            ></textarea>
          </div>

          <div className="modal-actions" style={{ display: 'flex', gap: '1rem', marginTop: '2rem' }}>
            <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" style={{ flex: 1 }} disabled={submitting}>
              {submitting ? 'Submitting...' : 'Post Review'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ReviewModal;
