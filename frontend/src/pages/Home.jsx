import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Navbar from '../components/Navbar';
import ProductCard from '../components/ProductCard';

const Home = () => {
  const [categories, setCategories] = useState([]);
  const [categoryProducts, setCategoryProducts] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchHomeData = async () => {
      try {
        setLoading(true);
        // 1. Fetch categories
        const catRes = await api.get('/catalog/categories');
        const fetchedCategories = catRes.data.data || [];
        setCategories(fetchedCategories);

        // 2. For each category, fetch its products
        const productsMap = {};
        await Promise.all(
          fetchedCategories.map(async (category) => {
            try {
              const prodRes = await api.get(`/catalog/categories/${category.id}/products`);
              // limit to 8 products per category for display
              productsMap[category.id] = (prodRes.data.data || []).slice(0, 8);
            } catch (err) {
              console.error(`Failed to fetch products for category ${category.id}`, err);
              productsMap[category.id] = [];
            }
          })
        );
        
        setCategoryProducts(productsMap);
      } catch (err) {
        console.error('Failed to load home page data', err);
        setError('Could not load categories and products.');
      } finally {
        setLoading(false);
      }
    };

    fetchHomeData();
  }, []);

  return (
    <div className="page-container">
      <Navbar />
      
      <main className="main-content">
        <h1 className="home-title">Shop by Category</h1>
        
        {loading && <div className="loading-state">Loading products...</div>}
        {error && <div className="alert alert-error">{error}</div>}
        
        {!loading && !error && categories.length === 0 && (
          <div className="empty-state">No categories found.</div>
        )}

        {categories.map((category) => {
          const products = categoryProducts[category.id] || [];
          if (products.length === 0) return null; // hide empty categories
          
          return (
            <div key={category.id} className="category-section">
              <h2 className="category-title">{category.name}</h2>
              <div className="product-scroll-container">
                {products.map(product => (
                  <ProductCard key={product.id} product={product} />
                ))}
              </div>
            </div>
          );
        })}
      </main>
    </div>
  );
};

export default Home;
