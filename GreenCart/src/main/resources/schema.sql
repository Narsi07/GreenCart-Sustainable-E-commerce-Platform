CREATE TABLE users (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  eco_points INT DEFAULT 0,
  total_carbon_saved DECIMAL(10,2) DEFAULT 0
);

CREATE TABLE products (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  tags VARCHAR(512),
  seller_id BIGINT,
  location VARCHAR(255)
);

CREATE TABLE orders (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  buyer_id BIGINT NOT NULL,
  status VARCHAR(50) NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  carbon_footprint DECIMAL(10,2),
  delivery_method VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  delivery_partner_id BIGINT,
  delivery_run_id BIGINT,
  buyer_address VARCHAR(512),
  seller_location VARCHAR(255)
);

CREATE TABLE order_items (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10,2) NOT NULL
);

CREATE TABLE delivery_runs (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  pickup_point_location VARCHAR(512) NOT NULL,
  status VARCHAR(50) NOT NULL,
  total_distance DECIMAL(10,2) DEFAULT 0,
  estimated_carbon DECIMAL(10,2) DEFAULT 0,
  scheduled_time TIMESTAMP,
  delivery_partner_id BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cart_items (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  buyer_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1
);
