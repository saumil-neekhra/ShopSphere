import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../services/api';
import ReviewModal from '../components/ReviewModal';
import NotificationModal from '../components/NotificationModal';

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Frontend Filters
  const [statusFilter, setStatusFilter] = useState('');
  const [dateFilter, setDateFilter] = useState('');
  const [sortOption, setSortOption] = useState('latest');

  // Review Modal State
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [showReviewModal, setShowReviewModal] = useState(false);
  const [notification, setNotification] = useState(null);

  useEffect(() => {
    const fetchOrders = async () => {
      setLoading(true);
      setError(null);
      try {
        const params = statusFilter ? { status: statusFilter } : {};
        const res = await api.get('/orders/search', { params });
        setOrders(res.data.data || []);
      } catch (err) {
        setError('Failed to fetch orders.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchOrders();
  }, [statusFilter]);

  const handleCancelOrder = async (orderId) => {
    if (!window.confirm('Are you sure you want to cancel this order?')) return;
    try {
      await api.post(`/orders/${orderId}/cancel`);
      setNotification('Order cancelled successfully.');
      // Refresh orders
      const params = statusFilter ? { status: statusFilter } : {};
      const res = await api.get('/orders/search', { params });
      setOrders(res.data.data || []);
    } catch (err) {
      setNotification(err.response?.data?.message || 'Failed to cancel order.');
    }
  };

  // Apply frontend date filter and sorting
  const processedOrders = [...orders]
    .filter(order => {
      if (!dateFilter) return true;
      const orderDate = new Date(order.placedAt || order.createdAt).toISOString().split('T')[0];
      return orderDate === dateFilter;
    })
    .sort((a, b) => {
      const dateA = new Date(a.placedAt || a.createdAt).getTime();
      const dateB = new Date(b.placedAt || b.createdAt).getTime();
      return sortOption === 'latest' ? dateB - dateA : dateA - dateB;
    });

  if (loading) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content" style={{ textAlign: 'center' }}>
          <h2>Loading Orders...</h2>
        </main>
      </div>
    );
  }

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <h1 className="home-title">My Orders</h1>

        {/* Filter Section */}
        <div className="orders-filter-section">
          <div className="filter-group">
            <label className="filter-label">Order Date</label>
            <input 
              type="date" 
              className="filter-input" 
              value={dateFilter}
              onChange={(e) => setDateFilter(e.target.value)}
            />
          </div>

          <div className="filter-group">
            <label className="filter-label">Status</label>
            <select 
              className="filter-select" 
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="">All Statuses</option>
              <option value="PLACED">Placed</option>
              <option value="DELIVERED">Delivered</option>
              <option value="CANCELLED">Cancelled</option>
              <option value="SHIPPED">Shipped</option>
            </select>
          </div>

          <div className="filter-group">
            <label className="filter-label">Sort</label>
            <select 
              className="filter-select" 
              value={sortOption}
              onChange={(e) => setSortOption(e.target.value)}
            >
              <option value="latest">Latest First</option>
              <option value="oldest">Oldest First</option>
            </select>
          </div>
          
          <button 
            className="btn btn-outline" 
            style={{ alignSelf: 'flex-end', marginBottom: '1.25rem' }}
            onClick={() => { setDateFilter(''); setStatusFilter(''); setSortOption('latest'); }}
          >
            Clear Filters
          </button>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        {!loading && !error && processedOrders.length === 0 ? (
          <div className="empty-state">No orders found matching your criteria.</div>
        ) : (
          <div className="orders-list">
            {processedOrders.map(order => {
              const canCancel = order.status !== 'DELIVERED' && order.status !== 'CANCELLED';
              const displayDate = new Date(order.placedAt || order.createdAt).toLocaleDateString();

              return (
                <div key={order.id} className="order-card">
                  <div className="order-header">
                    <div>
                      <strong>Order #{order.id}</strong>
                      <span className="order-date">Placed on: {displayDate}</span>
                    </div>
                    <div className="order-status-actions">
                      <span className={`status-badge status-${order.status?.toLowerCase()}`}>
                        {order.status}
                      </span>
                      {canCancel && (
                        <button 
                          className="btn-outline text-error" 
                          style={{ marginLeft: '1rem', padding: '0.25rem 0.75rem' }}
                          onClick={() => handleCancelOrder(order.id)}
                        >
                          Cancel Order
                        </button>
                      )}
                    </div>
                  </div>

                  <div className="order-items-container">
                    {order.items && order.items.map(item => (
                      <div key={item.id || item.productId} className="order-item-row">
                        {item.imageUrl ? (
                          <img src={item.imageUrl} alt={item.productName} className="oi-image-placeholder" style={{ objectFit: 'cover', padding: 0 }} />
                        ) : (
                          <div className="oi-image-placeholder">IMG</div>
                        )}
                        <div className="oi-details">
                          <h4 className="oi-name">{item.productName}</h4>
                          <p className="oi-qty">Qty: {item.quantity}</p>
                        </div>
                        <div className="oi-price">
                          {(item.unitPrice * item.quantity).toFixed(2)}
                        </div>
                        <div className="oi-actions" style={{ marginLeft: '1rem' }}>
                          <button 
                            className="btn btn-sm btn-outline" 
                            style={{ padding: '0.2rem 0.5rem', fontSize: '0.8rem' }}
                            onClick={() => {
                              setSelectedProduct(item);
                              setShowReviewModal(true);
                            }}
                          >
                            Rate & Review
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                  
                  <div className="order-footer">
                    <span>Total Amount:</span>
                    <span className="order-total-price">{order.totalAmount?.toFixed(2)}</span>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </main>

      {showReviewModal && selectedProduct && (
        <ReviewModal 
          product={selectedProduct} 
          onClose={() => setShowReviewModal(false)} 
          onSuccess={() => {
            setShowReviewModal(false);
            setNotification('Thank you for your review!');
          }}
        />
      )}

      {notification && (
        <NotificationModal 
          message={notification} 
          onClose={() => setNotification(null)} 
        />
      )}
    </div>
  );
};

export default Orders;
