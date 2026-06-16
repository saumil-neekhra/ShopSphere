import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../services/api';

const AdminDashboard = () => {
  const [metrics, setMetrics] = useState({
    targetTotalOrders: 0,
    targetTotalUsers: 0,
    targetTotalRevenue: 0,
    lowStockAlertsCount: 0
  });
  const [customerCount, setCustomerCount] = useState(0);
  const [lowStockAlerts, setLowStockAlerts] = useState([]);
  const [loading, setLoading] = useState(false);

  // Forms state
  const [categoryForm, setCategoryForm] = useState({ name: '', description: '', imageUrl: '', isActive: true });
  const [productForm, setProductForm] = useState({ name: '', description: '', price: '', originalPrice: '', stockQuantity: '', imageUrl: '', categoryId: '', isFeatured: false, isActive: true });
  const [adminForm, setAdminForm] = useState({ name: '', email: '', password: '', role: 'ADMIN' });
  const [orderStatusForm, setOrderStatusForm] = useState({ orderId: '', status: 'SHIPPED' });
  const [inventoryForm, setInventoryForm] = useState({ productId: '', quantity: '' });

  // Search states
  const [userSearchEmail, setUserSearchEmail] = useState('');
  const [userSearchResult, setUserSearchResult] = useState(null);
  const [userOrdersResult, setUserOrdersResult] = useState(null);

  const [productSearchQuery, setProductSearchQuery] = useState('');
  const [productSearchResult, setProductSearchResult] = useState(null);

  const [categorySearchQuery, setCategorySearchQuery] = useState('');
  const [categorySearchResult, setCategorySearchResult] = useState(null);

  const [showAdminForm, setShowAdminForm] = useState(false);

  useEffect(() => {
    fetchMetrics();
  }, []);

  const fetchMetrics = async () => {
    try {
      // Fetch admin metrics (orders, revenue)
      const res = await api.get('/admin/dashboard/metrics');
      if (res.data && res.data.data) {
        setMetrics(res.data.data);
      }
      
      // Fetch real customer count
      const countRes = await api.get('/auth/admin/users/customer-count');
      if (countRes.data && countRes.data.data !== undefined) {
        setCustomerCount(countRes.data.data);
      }
      
      // Fetch rich low stock alerts
      const alertsRes = await api.get('/admin/dashboard/low-stock-alerts');
      if (alertsRes.data && alertsRes.data.data) {
        setLowStockAlerts(alertsRes.data.data);
      }
    } catch (error) {
      console.error('Failed to fetch metrics', error);
    }
  };

  const handleSyncMetrics = async () => {
    try {
      setLoading(true);
      const res = await api.post('/admin/dashboard/metrics/sync');
      if (res.data && res.data.data) {
        setMetrics(res.data.data);
        alert('Metrics synchronized successfully');
      }
    } catch (error) {
      console.error('Failed to sync metrics', error);
      alert('Failed to sync metrics');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCategory = async (e) => {
    e.preventDefault();
    try {
      await api.post('/catalog/admin/categories', categoryForm);
      alert('Category created successfully');
      setCategoryForm({ name: '', description: '', imageUrl: '', isActive: true });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to create category');
    }
  };

  const handleAddProduct = async (e) => {
    e.preventDefault();
    try {
      await api.post('/catalog/admin/products', {
        ...productForm,
        price: parseFloat(productForm.price),
        originalPrice: parseFloat(productForm.originalPrice),
        stockQuantity: parseInt(productForm.stockQuantity),
        categoryId: parseInt(productForm.categoryId)
      });
      alert('Product added successfully');
      setProductForm({ name: '', description: '', price: '', originalPrice: '', stockQuantity: '', imageUrl: '', categoryId: '', isFeatured: false, isActive: true });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to add product');
    }
  };

  const handleCreateAdmin = async (e) => {
    e.preventDefault();
    try {
      await api.post('/auth/admin/create', adminForm);
      alert('Admin created successfully');
      setAdminForm({ name: '', email: '', password: '', role: 'ADMIN' });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to create admin');
    }
  };

  const handleUpdateOrderStatus = async (e) => {
    e.preventDefault();
    try {
      await api.patch(`/orders/admin/orders/${orderStatusForm.orderId}/status?status=${orderStatusForm.status}`);
      alert('Order status updated successfully');
      setOrderStatusForm({ orderId: '', status: 'SHIPPED' });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update order status');
    }
  };

  const handleIncreaseInventory = async (e) => {
    e.preventDefault();
    try {
      await api.put(`/catalog/products/${inventoryForm.productId}/increase-stock?quantity=${inventoryForm.quantity}`);
      alert('Inventory increased successfully');
      setInventoryForm({ productId: '', quantity: '' });
      fetchMetrics(); // refresh alerts if any were resolved
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update inventory');
    }
  };

  const handleSearchUser = async (e) => {
    e.preventDefault();
    try {
      const userRes = await api.get(`/auth/admin/users/search?email=${encodeURIComponent(userSearchEmail.trim())}`);
      const user = userRes.data.data;
      setUserSearchResult(user);
      
      if (user && user.id) {
        const orderRes = await api.get(`/orders/admin/orders?userId=${user.id}`);
        setUserOrdersResult(orderRes.data.data);
      }
    } catch (err) {
      alert(err.response?.data?.message || 'User not found');
      setUserSearchResult(null);
      setUserOrdersResult(null);
    }
  };

  const handleSearchProduct = async (e) => {
    e.preventDefault();
    try {
      const res = await api.get(`/catalog/products/search?q=${productSearchQuery}&page=0&size=5`);
      setProductSearchResult(res.data.data.content || []);
    } catch (err) {
      alert('Product search failed');
      setProductSearchResult(null);
    }
  };

  const handleSearchCategory = async (e) => {
    e.preventDefault();
    try {
      const res = await api.get(`/catalog/categories/search?q=${categorySearchQuery}`);
      setCategorySearchResult(res.data.data || []);
    } catch (err) {
      alert('Category search failed');
      setCategorySearchResult(null);
    }
  };

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <h1 className="home-title">Admin Dashboard</h1>

        {/* --- METRICS SECTION --- */}
        <div style={{ marginBottom: '3rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', borderBottom: '2px solid var(--border-color)', paddingBottom: '0.5rem' }}>
            <h2 style={{ margin: 0 }}>Platform Metrics</h2>
            <button className="btn-outline" style={{ padding: '0.25rem 0.75rem', fontSize: '0.85rem' }} onClick={handleSyncMetrics}>Sync Real-time Data</button>
          </div>
          <div className="admin-metrics-grid">
            <div className="metric-card">
              <h3>Total Orders</h3>
              <p className="metric-value">{metrics.targetTotalOrders}</p>
            </div>
            <div className="metric-card">
              <h3>Total Users</h3>
              <p className="metric-value">{customerCount}</p>
            </div>
            <div className="metric-card">
              <h3>Total Revenue</h3>
              <p className="metric-value">{metrics.targetTotalRevenue?.toFixed(2) || '0.00'}</p>
            </div>
            <div className="metric-card" style={{ gridColumn: 'span 2' }}>
              <h3>Low Stock Alerts</h3>
              <p className="metric-value text-error" style={{marginBottom: '0.5rem'}}>{lowStockAlerts.length}</p>
              {lowStockAlerts.length > 0 && (
                <div style={{maxHeight: '150px', overflowY: 'auto', fontSize: '0.9rem'}}>
                  <ul style={{listStyle: 'none', padding: 0, textAlign: 'left'}}>
                    {lowStockAlerts.map(alert => (
                      <li key={alert.id} style={{borderBottom: '1px solid #ccc', padding: '0.5rem 0'}}>
                        <strong>{alert.productName}</strong> (ID: {alert.productId}) - Stock: <span className="text-error">{alert.currentStock}</span>
                        <span style={{fontSize: '0.8rem', color: '#666', marginLeft: '1rem'}}>Threshold: {alert.threshold}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* --- SEARCH TOOLS SECTION --- */}
        <div style={{ marginBottom: '3rem' }}>
          <h2 style={{ marginBottom: '1rem', borderBottom: '2px solid var(--border-color)', paddingBottom: '0.5rem' }}>Search & Lookup Tools</h2>
          <div className="admin-forms-grid">
            <div className="admin-card">
              <h2>Search User & Orders</h2>
              <form onSubmit={handleSearchUser}>
                <input type="email" className="form-input" placeholder="User Email" value={userSearchEmail} onChange={(e) => setUserSearchEmail(e.target.value)} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Search User</button>
              </form>
              {userSearchResult && (
                <div style={{ marginTop: '1rem', padding: '1rem', backgroundColor: 'var(--bg-color)', borderRadius: '4px' }}>
                  <p><strong>User ID:</strong> {userSearchResult.id}</p>
                  <p><strong>Name:</strong> {userSearchResult.name}</p>
                  {userOrdersResult && userOrdersResult.length > 0 ? (
                    <div style={{ marginTop: '0.5rem' }}>
                      <p><strong>Recent Orders:</strong></p>
                      <ul style={{ listStyle: 'none', padding: 0, fontSize: '0.9rem' }}>
                        {userOrdersResult.map(o => (
                          <li key={o.id} style={{ marginBottom: '0.5rem', borderBottom: '1px solid #ccc', paddingBottom: '0.25rem' }}>
                          Order #{o.id} - {o.status} ({o.totalAmount})
                          </li>
                        ))}
                      </ul>
                    </div>
                  ) : (
                    <p style={{ marginTop: '0.5rem', color: '#666' }}>No orders found for this user.</p>
                  )}
                </div>
              )}
            </div>

            <div className="admin-card">
              <h2>Search Product Catalog</h2>
              <form onSubmit={handleSearchProduct}>
                <input type="text" className="form-input" placeholder="Product Name or Keyword" value={productSearchQuery} onChange={(e) => setProductSearchQuery(e.target.value)} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Search Product</button>
              </form>
              {productSearchResult && (
                <div style={{ marginTop: '1rem', padding: '1rem', backgroundColor: 'var(--bg-color)', borderRadius: '4px', maxHeight: '200px', overflowY: 'auto' }}>
                  {productSearchResult.length > 0 ? (
                    <ul style={{ listStyle: 'none', padding: 0, fontSize: '0.9rem' }}>
                      {productSearchResult.map(p => (
                        <li key={p.id} style={{ marginBottom: '0.5rem', borderBottom: '1px solid #ccc', paddingBottom: '0.25rem' }}>
                          <strong>#{p.id} - {p.name}</strong><br/>
                          Category ID: {p.categoryId} | Stock: {p.stockQuantity} | Price: {p.price}
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p style={{ color: '#666' }}>No products found.</p>
                  )}
                </div>
              )}
            </div>

            <div className="admin-card">
              <h2>Search Categories</h2>
              <form onSubmit={handleSearchCategory}>
                <input type="text" className="form-input" placeholder="Category Name" value={categorySearchQuery} onChange={(e) => setCategorySearchQuery(e.target.value)} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Search Category</button>
              </form>
              {categorySearchResult && (
                <div style={{ marginTop: '1rem', padding: '1rem', backgroundColor: 'var(--bg-color)', borderRadius: '4px', maxHeight: '200px', overflowY: 'auto' }}>
                  {categorySearchResult.length > 0 ? (
                    <ul style={{ listStyle: 'none', padding: 0, fontSize: '0.9rem' }}>
                      {categorySearchResult.map(c => (
                        <li key={c.id} style={{ marginBottom: '0.5rem', borderBottom: '1px solid #ccc', paddingBottom: '0.25rem' }}>
                          <strong>#{c.id} - {c.name}</strong><br/>
                          Status: {c.isActive ? 'Active' : 'Inactive'}
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p style={{ color: '#666' }}>No categories found.</p>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* --- CATALOG MANAGEMENT SECTION --- */}
        <div style={{ marginBottom: '3rem' }}>
          <h2 style={{ marginBottom: '1rem', borderBottom: '2px solid var(--border-color)', paddingBottom: '0.5rem' }}>Catalog Management</h2>
          <div className="admin-forms-grid">
            <div className="admin-card">
              <h2>Create New Category</h2>
              <form onSubmit={handleCreateCategory}>
                <input className="form-input" placeholder="Category Name" value={categoryForm.name} onChange={(e) => setCategoryForm({...categoryForm, name: e.target.value})} required />
                <input className="form-input" placeholder="Image URL" value={categoryForm.imageUrl} onChange={(e) => setCategoryForm({...categoryForm, imageUrl: e.target.value})} />
                <textarea className="form-input" placeholder="Description" rows="2" value={categoryForm.description} onChange={(e) => setCategoryForm({...categoryForm, description: e.target.value})} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Create Category</button>
              </form>
            </div>

            <div className="admin-card">
              <h2>Add Product to Category</h2>
              <form onSubmit={handleAddProduct}>
                <input className="form-input" placeholder="Product Name" value={productForm.name} onChange={(e) => setProductForm({...productForm, name: e.target.value})} required />
                <div style={{display: 'flex', gap: '1rem', marginTop: '1rem'}}>
                  <input type="number" className="form-input" placeholder="Price" value={productForm.price} onChange={(e) => setProductForm({...productForm, price: e.target.value})} required />
                  <input type="number" className="form-input" placeholder="Original Price" value={productForm.originalPrice} onChange={(e) => setProductForm({...productForm, originalPrice: e.target.value})} />
                </div>
                <div style={{display: 'flex', gap: '1rem', marginTop: '1rem'}}>
                  <input type="number" className="form-input" placeholder="Stock Qty" value={productForm.stockQuantity} onChange={(e) => setProductForm({...productForm, stockQuantity: e.target.value})} required />
                  <input type="number" className="form-input" placeholder="Category ID" value={productForm.categoryId} onChange={(e) => setProductForm({...productForm, categoryId: e.target.value})} required />
                </div>
                <input className="form-input" placeholder="Image URL" style={{marginTop: '1rem'}} value={productForm.imageUrl} onChange={(e) => setProductForm({...productForm, imageUrl: e.target.value})} />
                <textarea className="form-input" placeholder="Description" rows="2" value={productForm.description} onChange={(e) => setProductForm({...productForm, description: e.target.value})} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Add Product</button>
              </form>
            </div>

            <div className="admin-card">
              <h2>Increase Inventory Stock</h2>
              <form onSubmit={handleIncreaseInventory}>
                <input type="number" className="form-input" placeholder="Product ID" value={inventoryForm.productId} onChange={(e) => setInventoryForm({...inventoryForm, productId: e.target.value})} required />
                <input type="number" className="form-input" placeholder="Amount to Add" value={inventoryForm.quantity} onChange={(e) => setInventoryForm({...inventoryForm, quantity: e.target.value})} required />
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Increase Stock</button>
              </form>
            </div>
          </div>
        </div>

        {/* --- ORDER MANAGEMENT SECTION --- */}
        <div style={{ marginBottom: '3rem' }}>
          <h2 style={{ marginBottom: '1rem', borderBottom: '2px solid var(--border-color)', paddingBottom: '0.5rem' }}>Order Management</h2>
          <div className="admin-forms-grid">
            <div className="admin-card">
              <h2>Update Order Status</h2>
              <form onSubmit={handleUpdateOrderStatus}>
                <input type="number" className="form-input" placeholder="Order ID" value={orderStatusForm.orderId} onChange={(e) => setOrderStatusForm({...orderStatusForm, orderId: e.target.value})} required />
                <select className="form-input" value={orderStatusForm.status} onChange={(e) => setOrderStatusForm({...orderStatusForm, status: e.target.value})}>
                  <option value="SHIPPED">Shipped</option>
                  <option value="DELIVERED">Delivered</option>
                  <option value="CANCELLED">Cancelled</option>
                </select>
                <button type="submit" className="btn" style={{marginTop: '1rem'}}>Update Status</button>
              </form>
            </div>
          </div>
        </div>

        {/* --- SYSTEM ADMINISTRATION SECTION --- */}
        <div style={{ marginBottom: '3rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', borderBottom: '2px solid var(--border-color)', paddingBottom: '0.5rem' }}>
            <h2 style={{ margin: 0 }}>System Administration</h2>
            <button 
              className="btn-outline" 
              style={{ padding: '0.25rem 0.75rem', fontSize: '0.85rem' }}
              onClick={() => setShowAdminForm(!showAdminForm)}
            >
              {showAdminForm ? 'Hide' : 'Reveal'} Admin Tools
            </button>
          </div>
          
          {showAdminForm && (
            <div className="admin-forms-grid">
              <div className="admin-card">
                <h2>Create New Admin</h2>
                <form onSubmit={handleCreateAdmin}>
                  <input className="form-input" placeholder="Name" value={adminForm.name} onChange={(e) => setAdminForm({...adminForm, name: e.target.value})} required />
                  <input type="email" className="form-input" placeholder="Email" value={adminForm.email} onChange={(e) => setAdminForm({...adminForm, email: e.target.value})} required />
                  <input type="password" className="form-input" placeholder="Password" value={adminForm.password} onChange={(e) => setAdminForm({...adminForm, password: e.target.value})} autoComplete="new-password" required />
                  <button type="submit" className="btn" style={{marginTop: '1rem'}}>Create Admin</button>
                </form>
              </div>
            </div>
          )}
        </div>

      </main>
    </div>
  );
};

export default AdminDashboard;
