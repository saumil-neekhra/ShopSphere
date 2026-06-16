import React from 'react';
import Navbar from '../components/Navbar';

const PlaceholderPage = ({ title }) => (
  <div className="page-container">
    <Navbar />
    <main className="main-content" style={{ textAlign: 'center', marginTop: '50px' }}>
      <h1>{title}</h1>
      <p>This page is under construction (Phase 3+).</p>
    </main>
  </div>
);

// No placeholders remaining
