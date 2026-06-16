-- ================================================
-- CATALOG SERVICE SEED DATA
-- 6 Categories + 21 Products
-- ================================================

USE catalog_db;

-- Clear existing data (safe to re-run)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE products;
TRUNCATE TABLE categories;
SET FOREIGN_KEY_CHECKS = 1;

-- ================================================
-- CATEGORIES
-- ================================================
INSERT INTO categories (name, description, image_url, is_active, created_at) VALUES
('Electronics',     'Smartphones, laptops, and all electronic gadgets',         'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400', 1, NOW()),
('Fashion',         'Clothing, footwear, and accessories for men and women',    'https://images.unsplash.com/photo-1445205170230-053b83016050?w=400', 1, NOW()),
('Home & Kitchen',  'Furniture, appliances, and kitchenware for your home',     'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', 1, NOW()),
('Sports & Fitness','Gym equipment, sports gear, and outdoor accessories',      'https://images.unsplash.com/photo-1574680096145-d05b474e2155?w=400', 1, NOW()),
('Books',           'Fiction, non-fiction, textbooks and educational material', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400', 1, NOW()),
('Beauty & Health', 'Skincare, haircare, and personal wellness products',       'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=400', 1, NOW());

-- ================================================
-- PRODUCTS
-- ================================================

-- Electronics (category_id = 1) — 4 products
INSERT INTO products (name, description, price, original_price, stock_quantity, image_url, category_id, is_featured, is_active, created_at, updated_at) VALUES
('iPhone 15 Pro',
 'Apple iPhone 15 Pro with A17 Pro chip, 48MP camera system, and titanium design. Available in 256GB.',
 119999.00, 129999.00, 45,
 'https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400', 1, 1, 1, NOW(), NOW()),

('Samsung Galaxy S24 Ultra',
 'Samsung flagship with 200MP camera, S-Pen, Snapdragon 8 Gen 3, and 5000mAh battery.',
 109999.00, 124999.00, 30,
 'https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400', 1, 1, 1, NOW(), NOW()),

('Sony WH-1000XM5 Headphones',
 'Industry-leading noise cancelling wireless headphones with 30-hour battery life and multipoint connection.',
 29999.00, 34999.00, 80,
 'https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400', 1, 0, 1, NOW(), NOW()),

('Dell XPS 15 Laptop',
 'Premium 15.6 inch OLED laptop with Intel Core i9, 32GB RAM, 1TB SSD, and NVIDIA RTX 4070 GPU.',
 189999.00, 209999.00, 15,
 'https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=400', 1, 1, 1, NOW(), NOW()),

-- Fashion (category_id = 2) — 4 products
('Levis 511 Slim Jeans',
 'Classic slim-fit jeans in stretch denim. Sits below waist, slim through hip and thigh.',
 3499.00, 4999.00, 200,
 'https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=400', 2, 0, 1, NOW(), NOW()),

('Nike Air Max 270',
 'Lifestyle shoe with Max Air unit in heel for all-day comfort. Mesh upper for breathability.',
 12999.00, 14999.00, 120,
 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400', 2, 1, 1, NOW(), NOW()),

('Ray-Ban Aviator Classic',
 'Iconic pilot-inspired sunglasses with crystal lenses and gold-tone metal frame. UV400 protection.',
 11499.00, 13000.00, 60,
 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=400', 2, 0, 1, NOW(), NOW()),

('Allen Solly Formal Shirt',
 'Regular fit formal shirt in premium cotton. Perfect for office wear. Available in multiple colors.',
 1999.00, 2499.00, 350,
 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=400', 2, 0, 1, NOW(), NOW()),

-- Home & Kitchen (category_id = 3) — 3 products
('Instant Pot Duo 7-in-1',
 'Multi-use pressure cooker, slow cooker, rice cooker, steamer, saute pan, yogurt maker and warmer. 6 Qt.',
 8999.00, 10999.00, 75,
 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', 3, 1, 1, NOW(), NOW()),

('Dyson V15 Detect Vacuum',
 'Cordless vacuum with laser dust detection and HEPA filtration. Up to 60 min runtime.',
 59999.00, 65999.00, 25,
 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400', 3, 0, 1, NOW(), NOW()),

('IKEA KALLAX Shelf Unit',
 'Versatile shelving unit that can be used as room divider or shelf. Fits 33x33cm boxes.',
 7999.00, 8999.00, 40,
 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400', 3, 0, 1, NOW(), NOW()),

-- Sports & Fitness (category_id = 4) — 4 products
('Fitbit Charge 6',
 'Advanced fitness tracker with built-in GPS, heart rate monitoring, sleep tracking, and 7-day battery.',
 14999.00, 17999.00, 90,
 'https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=400', 4, 1, 1, NOW(), NOW()),

('Decathlon Yoga Mat Premium',
 'Non-slip 6mm thick yoga mat with alignment lines. Made from eco-friendly TPE material.',
 1499.00, 1999.00, 500,
 'https://images.unsplash.com/photo-1601925228869-c56c0ff40dd4?w=400', 4, 0, 1, NOW(), NOW()),

('Adjustable Dumbbell Set 2-24kg',
 'Space-saving adjustable dumbbells replacing 15 sets. Dial system for quick weight adjustment.',
 24999.00, 29999.00, 35,
 'https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400', 4, 0, 1, NOW(), NOW()),

('Nivia Carbonite Basketball',
 'Official size and weight basketball with superior grip texture. Suitable for indoor and outdoor play.',
 1299.00, 1599.00, 150,
 'https://images.unsplash.com/photo-1546519638405-a57d47359d82?w=400', 4, 0, 1, NOW(), NOW()),

-- Books (category_id = 5) — 3 products
('Atomic Habits by James Clear',
 'An easy and proven way to build good habits and break bad ones. Number 1 New York Times bestseller.',
 499.00, 699.00, 1000,
 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400', 5, 1, 1, NOW(), NOW()),

('The Pragmatic Programmer',
 'Your journey to mastery. Classic software engineering book for developers at all levels.',
 799.00, 999.00, 300,
 'https://images.unsplash.com/photo-1461360370896-922624d12aa1?w=400', 5, 0, 1, NOW(), NOW()),

('Rich Dad Poor Dad',
 'Robert Kiyosakis number 1 personal finance book of all time. What the rich teach their kids about money.',
 349.00, 499.00, 800,
 'https://images.unsplash.com/photo-1553729459-efe14ef6055d?w=400', 5, 0, 1, NOW(), NOW()),

-- Beauty & Health (category_id = 6) — 3 products
('Minimalist 10% Niacinamide Serum',
 'Oil control and pore minimizing serum. Reduces blemishes and controls excess sebum. 30ml.',
 599.00, 799.00, 600,
 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400', 6, 1, 1, NOW(), NOW()),

('Philips Body Groomer Series 7000',
 'Full body groomer with skin-friendly rounded tips. 100% waterproof. Includes multiple comb attachments.',
 4999.00, 6999.00, 70,
 'https://images.unsplash.com/photo-1621607512022-6aecc4fed814?w=400', 6, 0, 1, NOW(), NOW()),

('Himalaya Neem Face Wash',
 'Purifying neem face wash that removes dirt and excess oil without stripping natural moisture. 150ml.',
 149.00, 199.00, 2000,
 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=400', 6, 0, 1, NOW(), NOW());

-- Verify
SELECT 'Categories inserted:' as '', COUNT(*) as count FROM categories;
SELECT 'Products inserted:' as '', COUNT(*) as count FROM products;
