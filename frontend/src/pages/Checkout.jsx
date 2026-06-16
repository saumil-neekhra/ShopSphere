import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';

const Checkout = () => {
  const location = useLocation();
  const navigate = useNavigate();

  // The order object was passed from Cart.jsx
  const [order, setOrder] = useState(location.state?.order || null);
  const passedAddress = location.state?.address || null;

  const [addressStr, setAddressStr] = useState('');
  const [deliveryMethod, setDeliveryMethod] = useState('Standard');
  const [paymentMode, setPaymentMode] = useState('');
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Initialize address if passed from Cart
  useEffect(() => {
    if (passedAddress) {
      setAddressStr(passedAddress);
    } else {
      // If no address was passed, maybe fetch from API or leave empty
    }

    if (!order) {
      // If someone navigates directly to /checkout, redirect to cart
      navigate('/cart');
    }
  }, [passedAddress, order, navigate]);

  const loadScript = (src) => {
    return new Promise((resolve) => {
      const script = document.createElement('script');
      script.src = src;
      script.onload = () => resolve(true);
      script.onerror = () => resolve(false);
      document.body.appendChild(script);
    });
  };

  const handlePlaceOrder = async () => {
    if (!addressStr.trim()) {
      alert("Please provide a shipping address.");
      return;
    }

    if (!paymentMode) {
      alert("Please select a payment method.");
      return;
    }

    setLoading(true);
    setError(null);
    try {
      // Step 1: Set Address
      await api.post(`/orders/checkout/${order.id}/address`, { address: addressStr });
      
      // Step 2: Set Delivery Method
      await api.post(`/orders/checkout/${order.id}/delivery`, { deliveryMethod });
      
      // Step 3: Initialize Payment
      const paymentRes = await api.post(`/orders/checkout/${order.id}/payment`, { mode: paymentMode });
      const paymentData = paymentRes.data.data;

      if (paymentMode === 'UPI' || paymentMode === 'CARD') {
        const res = await loadScript('https://checkout.razorpay.com/v1/checkout.js');

        if (!res) {
          alert('Razorpay SDK failed to load. Are you online?');
          setLoading(false);
          return;
        }

        const options = {
          key: paymentData.razorpayKeyId,
          amount: paymentData.amount * 100, // paise
          currency: "INR",
          name: "ShopSphere",
          description: "Purchase Description",
          order_id: paymentData.razorpayOrderId,
          handler: async function (response) {
            try {
              setLoading(true);
              const verifyRes = await api.post(`/orders/checkout/${order.id}/verify`, {
                razorpayPaymentId: response.razorpay_payment_id,
                razorpayOrderId: response.razorpay_order_id,
                razorpaySignature: response.razorpay_signature
              });
              alert('Payment successful and order placed!');
              navigate('/orders');
            } catch (err) {
              setError(err.response?.data?.message || 'Payment verification failed.');
            } finally {
              setLoading(false);
            }
          },
          prefill: {
            name: localStorage.getItem('role') || 'User',
            email: 'user@example.com',
            contact: '9999999999'
          },
          theme: {
            color: "#6366f1"
          }
        };

        const paymentObject = new window.Razorpay(options);
        paymentObject.open();
        setLoading(false); // Modal is open, wait for handler
      } else {
        // Step 4: Finalize/Place Order for COD
        await api.post(`/orders/checkout/${order.id}/place`);
        alert('Order placed successfully!');
        navigate('/orders');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Checkout failed. Please try again.');
      console.error(err);
      setLoading(false);
    }
  };

  if (!order) return null;

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <h1 className="home-title">Checkout</h1>

        {error && <div className="alert alert-error">{error}</div>}

        <div className="checkout-layout">
          {/* Left Column: Form Steps */}
          <div className="checkout-form-column">
            
            <section className="checkout-section">
              <h2>1. Shipping Address</h2>
              <div className="form-group" style={{ marginTop: '1rem' }}>
                <textarea 
                  className="form-input" 
                  rows="3" 
                  value={addressStr}
                  readOnly
                  style={{ backgroundColor: 'var(--bg-color)', cursor: 'not-allowed' }}
                  placeholder="Enter your full shipping address..."
                />
              </div>
            </section>

            <section className="checkout-section">
              <h2>2. Delivery Method</h2>
              <div className="checkout-options" style={{ marginTop: '1rem' }}>
                <label className="radio-label">
                  <input 
                    type="radio" 
                    value="Standard" 
                    checked={deliveryMethod === 'Standard'} 
                    onChange={() => setDeliveryMethod('Standard')} 
                  />
                  <span>Standard Delivery (3-5 Business Days)</span>
                </label>
                <label className="radio-label">
                  <input 
                    type="radio" 
                    value="Express" 
                    checked={deliveryMethod === 'Express'} 
                    onChange={() => setDeliveryMethod('Express')} 
                  />
                  <span>Express Delivery (1-2 Business Days)</span>
                </label>
              </div>
            </section>

            <section className="checkout-section">
              <h2>3. Payment Method</h2>
              <div className="checkout-options" style={{ marginTop: '1rem' }}>
                <label className="radio-label">
                  <input 
                    type="radio" 
                    value="COD" 
                    checked={paymentMode === 'COD'} 
                    onChange={() => setPaymentMode('COD')} 
                  />
                  <span>Cash on Delivery (COD)</span>
                </label>
                <label className="radio-label">
                  <input 
                    type="radio" 
                    value="UPI" 
                    checked={paymentMode === 'UPI'} 
                    onChange={() => setPaymentMode('UPI')} 
                  />
                  <span>UPI Payment</span>
                </label>
                <label className="radio-label">
                  <input 
                    type="radio" 
                    value="CARD" 
                    checked={paymentMode === 'CARD'} 
                    onChange={() => setPaymentMode('CARD')} 
                  />
                  <span>Credit/Debit Card</span>
                </label>
              </div>
            </section>

          </div>

          {/* Right Column: Order Summary */}
          <div className="checkout-summary-column">
            <h3>Order Summary</h3>
            <div className="summary-list">
              {order.items && order.items.map(item => (
                <div key={item.id || item.productId} className="summary-row">
                  <span>{item.productName} (x{item.quantity})</span>
                  <span>{(item.unitPrice * item.quantity).toFixed(2)}</span>
                </div>
              ))}
            </div>
            
            <div className="summary-total" style={{ borderTop: '1px solid var(--border-color)', paddingTop: '1rem', marginTop: '1rem' }}>
              <span>Total Amount</span>
              <span>{order.totalAmount?.toFixed(2)}</span>
            </div>

            <button 
              className="btn btn-buy-now" 
              onClick={handlePlaceOrder}
              disabled={loading}
              style={{ marginTop: '1.5rem' }}
            >
              {loading ? 'Processing...' : 'Place Order'}
            </button>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Checkout;
