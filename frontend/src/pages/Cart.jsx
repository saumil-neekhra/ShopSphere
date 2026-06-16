import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';
import NotificationModal from '../components/NotificationModal';

const Cart = () => {
  const navigate = useNavigate();
  
  const [cart, setCart] = useState(null);
  const [selectedAddress, setSelectedAddress] = useState(null);
  
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [notification, setNotification] = useState(null);

  // Fetch Cart & Addresses on Load
  useEffect(() => {
    const fetchCart = async () => {
      try {
        const cartRes = await api.get('/orders/cart');
        setCart(cartRes.data.data);
      } catch (err) {
        console.error('Failed to load cart', err);
      }
    };

    const fetchProfile = async () => {
      try {
        const userRes = await api.get('/auth/me');
        const userProfile = userRes.data.data;
        setSelectedAddress(userProfile.address || '');
      } catch (err) {
        console.error('Failed to load profile for address', err);
      }
    };

    const loadAll = async () => {
      setLoading(true);
      await Promise.allSettled([fetchCart(), fetchProfile()]);
      setLoading(false);
    };
    
    loadAll();
  }, []);

  const handleUpdateQuantity = async (productId, currentQty, change) => {
    if (currentQty + change <= 0) return;
    try {
      const res = await api.post('/orders/cart', {
        productId: productId,
        quantity: change
      });
      setCart(res.data.data);
    } catch (err) {
      setNotification(err.response?.data?.message || 'Failed to update quantity');
    }
  };

  const handleRemoveItem = async (itemId) => {
    try {
      await api.delete(`/orders/cart/${itemId}`);
      const res = await api.get('/orders/cart');
      setCart(res.data.data);
    } catch (err) {
      setNotification('Failed to remove item');
    }
  };

  const [isEditingAddress, setIsEditingAddress] = useState(false);
  const [tempAddress, setTempAddress] = useState('');

  const handleChangeAddress = () => {
    setTempAddress(selectedAddress);
    setIsEditingAddress(true);
  };

  const handleSaveAddress = async () => {
    try {
      await api.put('/auth/me', { address: tempAddress });
      setSelectedAddress(tempAddress);
      setIsEditingAddress(false);
    } catch (err) {
      setNotification('Failed to update address');
    }
  };

  const handleBuyNow = async () => {
    if (!cart || cart.items.length === 0) {
      setNotification('Cart is empty!');
      return;
    }
    if (!selectedAddress) {
      setNotification('Please add a shipping address before proceeding.');
      return;
    }
    try {
      const res = await api.post('/orders/checkout/start');
      const newOrder = res.data.data;
      navigate('/checkout', { state: { address: selectedAddress, order: newOrder } });
    } catch (err) {
      setNotification(err.response?.data?.message || 'Failed to start checkout');
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content" style={{ textAlign: 'center' }}>
          <h2>Loading Cart...</h2>
        </main>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content">
          <div className="alert alert-error">{error}</div>
        </main>
      </div>
    );
  }

  const hasItems = cart && cart.items && cart.items.length > 0;

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <h1 className="home-title">Shopping Cart</h1>
        
        <div className="cart-address-section">
          <div className="cart-address-info">
            <h3>Shipping Address</h3>
            {!isEditingAddress ? (
              <>
                {selectedAddress ? (
                  <p>{selectedAddress}</p>
                ) : (
                  <p className="text-error">No address found.</p>
                )}
                <button className="btn btn-outline" onClick={handleChangeAddress} style={{ marginTop: '0.5rem' }}>
                  Change
                </button>
              </>
            ) : (
              <>
                <textarea 
                  className="form-input" 
                  rows="3" 
                  value={tempAddress} 
                  onChange={(e) => setTempAddress(e.target.value)}
                  placeholder="Enter your shipping address"
                />
                <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.5rem' }}>
                  <button className="btn" onClick={handleSaveAddress}>Save</button>
                  <button className="btn btn-outline" onClick={() => setIsEditingAddress(false)}>Cancel</button>
                </div>
              </>
            )}
          </div>
        </div>

        {!hasItems ? (
          <div className="empty-state">
            <h2>Your cart is empty</h2>
            <button className="btn" style={{marginTop: '1rem', maxWidth: '200px'}} onClick={() => navigate('/')}>
              Continue Shopping
            </button>
          </div>
        ) : (
          <div className="cart-layout">
            <div className="cart-items-column">
              {cart.items.map(item => (
                <div key={item.id} className="cart-item-card">
                  {item.imageUrl ? (
                    <img src={item.imageUrl} alt={item.productName} className="ci-image-placeholder" style={{ objectFit: 'cover', padding: 0 }} />
                  ) : (
                    <div className="ci-image-placeholder">IMG</div>
                  )}
                  <div className="ci-details">
                    <h3 className="ci-name">{item.productName}</h3>
                    <p className="ci-price">{item.unitPrice?.toFixed(2)}</p>
                  </div>
                  <div className="ci-actions">
                    <div className="pd-quantity-selector" style={{ transform: 'scale(0.8)' }}>
                      <button 
                        className="btn-qty" 
                        onClick={() => handleUpdateQuantity(item.productId, item.quantity, -1)}
                        disabled={item.quantity <= 1}
                      >-</button>
                      <span className="qty-display">{item.quantity}</span>
                      <button 
                        className="btn-qty" 
                        onClick={() => handleUpdateQuantity(item.productId, item.quantity, 1)}
                      >+</button>
                    </div>
                    <button 
                      className="btn-remove" 
                      onClick={() => handleRemoveItem(item.id)}
                    >
                      Remove
                    </button>
                  </div>
                </div>
              ))}
            </div>

            <div className="cart-summary-column">
              <h3>Order Summary</h3>
              
              <div className="summary-list">
                {cart.items.map(item => (
                  <div key={item.id} className="summary-row">
                    <span>{item.productName} (x{item.quantity})</span>
                    <span>{(item.unitPrice * item.quantity).toFixed(2)}</span>
                  </div>
                ))}
              </div>
              
              <div className="summary-total">
                <span>Total Amount</span>
                <span>{cart.totalAmount?.toFixed(2)}</span>
              </div>
              
              <button 
                className="btn btn-buy-now" 
                onClick={handleBuyNow}
                disabled={!selectedAddress}
                style={{ opacity: !selectedAddress ? 0.6 : 1, cursor: !selectedAddress ? 'not-allowed' : 'pointer' }}
              >
                {!selectedAddress ? 'Add Address to Checkout' : 'Buy Now'}
              </button>
            </div>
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

export default Cart;
