-- ================================================
-- SUPABASE / POSTGRESQL CATALOG SERVICE SEED DATA
-- Includes Table Creation DDL and 6 Categories + 21 Products
-- ================================================

-- Create Categories Table if it does not exist
CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    image_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create Products Table if it does not exist
CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price NUMERIC(10, 2) NOT NULL,
    original_price NUMERIC(10, 2),
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    category_id BIGINT,
    is_featured BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL
);

-- Clear existing data (using CASCADE to handle foreign key dependencies)
TRUNCATE TABLE products RESTART IDENTITY CASCADE;
TRUNCATE TABLE categories RESTART IDENTITY CASCADE;

-- ================================================
-- CATEGORIES
-- ================================================
INSERT INTO categories (id, name, description, image_url, is_active, created_at) VALUES
(1, 'Electronics',     'Smartphones, laptops, and all electronic gadgets',         'https://sp-ao.shortpixel.ai/client/to_auto,q_glossy,ret_img,w_800,h_586/https://ikonic.com/wp-content/uploads/2023/10/industries-consumer-electronics.jpeg', true, CURRENT_TIMESTAMP),
(2, 'Fashion',         'Clothing, footwear, and accessories for men and women',    'https://static.vecteezy.com/system/resources/thumbnails/045/328/230/small/fashion-logo-design-template-suitable-for-clothing-brands-boutiques-fashion-blogs-apparel-websites-designer-portfolios-retail-shops-and-fashion-related-businesses-vector.jpg', true, CURRENT_TIMESTAMP),
(3, 'Home & Kitchen',  'Furniture, appliances, and kitchenware for your home',     'https://assets.architecturaldigest.in/photos/60083da0a8f83977417043d0/16:9/w_2560%2Cc_limit/Kitchen-problems-home-decor-interior-design-1366x768.jpg', true, CURRENT_TIMESTAMP),
(4, 'Sports & Fitness','Gym equipment, sports gear, and outdoor accessories',      'https://sgsuniversity.ac.in/wp-content/uploads/2023/11/20SOS-1.png', true, CURRENT_TIMESTAMP),
(5, 'Books',           'Fiction, non-fiction, textbooks and educational material', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTKnVp3abpKHU6VI-9TV3Rova8rKtVHp-b0Sg&s', true, CURRENT_TIMESTAMP),
(6, 'Beauty & Health', 'Skincare, haircare, and personal wellness products',       'https://img.magnific.com/premium-vector/beauty-health-illustration-with-natural-cosmetics-eco-products-skin-treatment-face_2175-13450.jpg', true, CURRENT_TIMESTAMP);

-- ================================================
-- PRODUCTS
-- ================================================

-- Electronics (category_id = 1) — 4 products
INSERT INTO products (id, name, description, price, original_price, stock_quantity, image_url, category_id, is_featured, is_active, created_at, updated_at) VALUES
(1, 'iPhone 15 Pro',
 'Apple iPhone 15 Pro with A17 Pro chip, 48MP camera system, and titanium design. Available in 256GB.',
 119999.00, 129999.00, 45,
 'https://buy.budli.in/cdn/shop/files/1_3c5e7be1-4d6a-463a-9f18-f275b57f864a.jpg?v=1780399324&width=800', 1, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(2, 'Samsung Galaxy S24 Ultra',
 'Samsung flagship with 200MP camera, S-Pen, Snapdragon 8 Gen 3, and 5000mAh battery.',
 109999.00, 124999.00, 30,
 'https://electronicparadise.in/cdn/shop/files/06_92876405-1eda-43d1-9e56-8094deed6d47.jpg?v=1707312585&width=1406', 1, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(3, 'Sony WH-1000XM5 Headphones',
 'Industry-leading noise cancelling wireless headphones with 30-hour battery life and multipoint connection.',
 29999.00, 34999.00, 80,
 'https://assets.ajio.com/medias/sys_master/root/20240703/D0wA/6685d9391d763220fac4fdd2/-1117Wx1400H-4944431190-multi-MODEL.jpg', 1, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(4, 'Dell XPS 15 Laptop',
 'Premium 15.6 inch OLED laptop with Intel Core i9, 32GB RAM, 1TB SSD, and NVIDIA RTX 4070 GPU.',
 189999.00, 209999.00, 15,
 'https://platform.theverge.com/wp-content/uploads/sites/2/chorus/uploads/chorus_asset/file/20030547/mchin_180905_4061_0009.jpg?quality=90&strip=all&crop=0,0,100,100', 1, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Fashion (category_id = 2) — 4 products
(5, 'Levis 511 Slim Jeans',
 'Classic slim-fit jeans in stretch denim. Sits below waist, slim through hip and thigh.',
 3499.00, 4999.00, 200,
 'https://levi.in/cdn/shop/files/A70870056_Back.jpg?v=1767769731&width=1445', 2, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(6, 'Nike Air Max 270',
 'Lifestyle shoe with Max Air unit in heel for all-day comfort. Mesh upper for breathability.',
 12999.00, 14999.00, 120,
 'https://assets.ajio.com/medias/sys_master/root1/20250829/GglQ/68b158648bfb9009acb84daa/-473Wx593H-469759280-red-MODEL.jpg', 2, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(7, 'Ray-Ban Aviator Classic',
 'Iconic pilot-inspired sunglasses with crystal lenses and gold-tone metal frame. UV400 protection.',
 11499.00, 13000.00, 60,
 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTdUAg5GLLcsekOeoeQgAhfKMkUG3bRc4zp9w&s', 2, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(8, 'Allen Solly Formal Shirt',
 'Regular fit formal shirt in premium cotton. Perfect for office wear. Available in multiple colors.',
 1999.00, 2499.00, 350,
 'https://imagescdn.allensolly.com/img/app/product/3/39627790-12958323.jpg?auto=format&w=390', 2, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Home & Kitchen (category_id = 3) — 3 products
(9, 'Instant Pot Duo 7-in-1',
 'Multi-use pressure cooker, slow cooker, rice cooker, steamer, saute pan, yogurt maker and warmer. 6 Qt.',
 8999.00, 10999.00, 75,
 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS1DZLnf9WfFuwmJyQdvNAOa7noxnpfOHBrhw&s', 3, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(10, 'Dyson V15 Detect Vacuum',
 'Cordless vacuum with laser dust detection and HEPA filtration. Up to 60 min runtime.',
 59999.00, 65999.00, 25,
 'https://dyson-h.assetsadobe2.com/is/image/content/dam/dyson/leap-petite-global/products/floorcare/sticks/v15-detect/pdp/gallery/Dyson-V15-Direct-HeroWithNasties-Core-LB.jpg?$responsive$&cropPathE=desktop&fit=stretch,1&wid=1040', 3, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(11, 'IKEA KALLAX Shelf Unit',
 'Versatile shelving unit that can be used as room divider or shelf. Fits 33x33cm boxes.',
 7999.00, 8999.00, 40,
 'https://www.ikea.com/in/en/images/products/kallax-shelving-unit-with-doors-white__1415020_pe975139_s5.jpg?f=s0', 3, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Sports & Fitness (category_id = 4) — 4 products
(12, 'Fitbit Charge 6',
 'Advanced fitness tracker with built-in GPS, heart rate monitoring, sleep tracking, and 7-day battery.',
 14999.00, 17999.00, 90,
 'https://sm.pcmag.com/pcmag_me/review/f/fitbit-cha/fitbit-charge-6_223q.jpg', 4, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(13, 'Decathlon Yoga Mat Premium',
 'Non-slip 6mm thick yoga mat with alignment lines. Made from eco-friendly TPE material.',
 1499.00, 1999.00, 500,
 'https://m.media-amazon.com/images/I/512evLuoUuL._AC_UF894,1000_QL80_.jpg', 4, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(14, 'Adjustable Dumbbell Set 2-24kg',
 'Space-saving adjustable dumbbells replacing 15 sets. Dial system for quick weight adjustment.',
 24999.00, 29999.00, 35,
 'https://cultstore.com/cdn/shop/files/2ndimage_pair.jpg?v=1773730411&width=1801', 4, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(15, 'Nivia Carbonite Basketball',
 'Official size and weight basketball with superior grip texture. Suitable for indoor and outdoor play.',
 1299.00, 1599.00, 150,
 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQfCpelowoFa2v2kupy7uefjnM_i3YbWY1gKA&s', 4, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Books (category_id = 5) — 3 products
(16, 'Atomic Habits by James Clear',
 'An easy and proven way to build good habits and break bad ones. Number 1 New York Times bestseller.',
 499.00, 699.00, 1000,
 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTrTSRjFkRwleM08uli9gsiAbIEpEFbPgdlZw&s', 5, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(17, 'The Pragmatic Programmer',
 'Your journey to mastery. Classic software engineering book for developers at all levels.',
 799.00, 999.00, 300,
 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS__pLZ7YIaj9W-w6Wgxi8f1vq4t0rCtMItTA&s', 5, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(18, 'Rich Dad Poor Dad',
 'Robert Kiyosakis number 1 personal finance book of all time. What the rich teach their kids about money.',
 349.00, 499.00, 800,
 'https://i.etsystatic.com/35612294/r/il/ab5075/4584991690/il_570xN.4584991690_jure.jpg', 5, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Beauty & Health (category_id = 6) — 3 products
(19, 'Minimalist 10% Niacinamide Serum',
 'Oil control and pore minimizing serum. Reduces blemishes and controls excess sebum. 30ml.',
 599.00, 799.00, 600,
 'https://sfycdn.speedsize.com/56385b25-4e17-4a9a-9bec-c421c18686fb/https://beminimalist.co/cdn/shop/files/Nia10New.png?v=1721398127&width=480', 6, true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(20, 'Philips Body Groomer Series 7000',
 'Full body groomer with skin-friendly rounded tips. 100% waterproof. Includes multiple comb attachments.',
 4999.00, 6999.00, 70,
 'https://m.media-amazon.com/images/I/717WgE0y22L.jpg', 6, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(21, 'Himalaya Neem Face Wash',
 'Purifying neem face wash that removes dirt and excess oil without stripping natural moisture. 150ml.',
 149.00, 199.00, 2000,
 'https://m.media-amazon.com/images/I/61Lqp0JfrAL._AC_UF350,350_QL80_.jpg', 6, false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Reset auto-increment sequences for next inserts
SELECT setval(pg_get_serial_sequence('categories', 'id'), coalesce(max(id), 1)) FROM categories;
SELECT setval(pg_get_serial_sequence('products', 'id'), coalesce(max(id), 1)) FROM products;
