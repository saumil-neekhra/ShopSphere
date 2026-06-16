import React, { useState, useEffect } from 'react';
import { useSearchParams, useNavigate, Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';

const Search = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const query = searchParams.get('q') || '';
  
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  
  // Pagination & Backend params
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [sort, setSort] = useState('id,asc');
  
  // Frontend Filters
  const [categoryFilter, setCategoryFilter] = useState('');
  const [maxPrice, setMaxPrice] = useState('');

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  
  const navigate = useNavigate();

  // Fetch Categories for Sidebar
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const res = await api.get('/catalog/categories');
        setCategories(res.data.data || []);
      } catch (err) {
        console.error('Failed to load categories', err);
      }
    };
    fetchCategories();
  }, []);

  // Fetch Search Results
  useEffect(() => {
    const fetchResults = async () => {
      setLoading(true);
      setError(null);
      try {
        // We always use /catalog/products/search if there's a query
        // If query is empty, we could fallback to /catalog/products
        const endpoint = query ? '/catalog/products/search' : '/catalog/products';
        const params = query ? { q: query, page, size: 10, sort } : { page, size: 10, sort };
        
        const res = await api.get(endpoint, { params });
        setProducts(res.data.data.content || []);
        setTotalPages(res.data.data.totalPages || 0);
      } catch (err) {
        setError('Failed to fetch search results.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchResults();
  }, [query, page, sort]);

  // Frontend Filtering
  const filteredProducts = products.filter(p => {
    let matchesCategory = true;
    let matchesPrice = true;
    
    if (categoryFilter) {
      matchesCategory = p.categoryId.toString() === categoryFilter;
    }
    if (maxPrice && !isNaN(maxPrice)) {
      matchesPrice = p.price <= parseFloat(maxPrice);
    }
    
    return matchesCategory && matchesPrice;
  });

  const handleAddToCart = async (e, productId) => {
    e.preventDefault();
    if (!localStorage.getItem('token')) {
      navigate('/login');
      return;
    }
    try {
      await api.post('/orders/cart', { productId, quantity: 1 });
      alert('Added to cart!');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to add to cart');
    }
  };

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="search-layout">
        <aside className="search-sidebar">
          <h3>Filters</h3>
          
          <div className="filter-group">
            <label className="filter-label">Sort By</label>
            <select 
              className="filter-select" 
              value={sort} 
              onChange={(e) => { setSort(e.target.value); setPage(0); }}
            >
              <option value="id,asc">Default</option>
              <option value="price,asc">Price: Low to High</option>
              <option value="price,desc">Price: High to Low</option>
            </select>
          </div>

          <div className="filter-group">
            <label className="filter-label">Category</label>
            <select 
              className="filter-select"
              value={categoryFilter}
              onChange={(e) => setCategoryFilter(e.target.value)}
            >
              <option value="">All Categories</option>
              {categories.map(c => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>

          <div className="filter-group">
            <label className="filter-label">Max Price</label>
            <input 
              type="number" 
              className="filter-input" 
              placeholder="e.g. 500"
              value={maxPrice}
              onChange={(e) => setMaxPrice(e.target.value)}
            />
          </div>
          
          <button 
            className="btn btn-outline" 
            style={{marginTop: '1rem'}}
            onClick={() => { setCategoryFilter(''); setMaxPrice(''); }}
          >
            Clear Local Filters
          </button>
        </aside>

        <section className="search-results">
          <h2 className="search-title">
            {query ? `Search Results for "${query}"` : 'All Products'}
          </h2>
          
          {loading && <div>Loading results...</div>}
          {error && <div className="alert alert-error">{error}</div>}
          
          {!loading && !error && filteredProducts.length === 0 && (
            <div className="empty-state">No products found matching your criteria.</div>
          )}

          <div className="product-list">
            {filteredProducts.map(product => (
              <div key={product.id} className="product-list-card">
                <div className="plc-image-container">
                  <img 
                    src={product.imageUrl || 'https://via.placeholder.com/150'} 
                    alt={product.name} 
                    className="plc-image"
                    onError={(e) => { e.target.src = 'https://via.placeholder.com/150' }}
                  />
                </div>
                <div className="plc-details">
                  <Link to={`/product/${product.id}`} className="plc-name-link">
                    <h3>{product.name}</h3>
                  </Link>
                  <p className="plc-desc">{product.description}</p>
                  <p className="plc-rating">⭐ 4.5/5 (Placeholder)</p>
                </div>
                <div className="plc-actions">
                  <span className="plc-price">{product.price?.toFixed(2)}</span>
                  <button 
                    className="btn-add-cart" 
                    onClick={(e) => handleAddToCart(e, product.id)}
                    disabled={product.stockQuantity <= 0}
                  >
                    {product.stockQuantity > 0 ? 'Add to Cart' : 'Out of Stock'}
                  </button>
                </div>
              </div>
            ))}
          </div>

          {/* Pagination Controls */}
          {totalPages > 1 && (
            <div className="pagination">
              <button 
                className="btn-pagination" 
                disabled={page === 0} 
                onClick={() => setPage(p => p - 1)}
              >
                Previous
              </button>
              <span className="page-info">Page {page + 1} of {totalPages}</span>
              <button 
                className="btn-pagination" 
                disabled={page === totalPages - 1} 
                onClick={() => setPage(p => p + 1)}
              >
                Next
              </button>
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

export default Search;
