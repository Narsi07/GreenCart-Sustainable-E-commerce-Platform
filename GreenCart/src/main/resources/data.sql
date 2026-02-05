-- Insert admin (pre-provisioned account)
-- Password: password123 (BCrypt hashed)
INSERT INTO users(email,password,role) VALUES ('admin@greencart.local','$2a$10$CyWLy7vV21C8j3glOo4xHO.FMA.GQGuVGEWutORTlKB0.xkForofu','ADMIN');

-- Insert sample seller
-- Password: password123 (BCrypt hashed)
INSERT INTO users(email,password,role) VALUES ('seller@greencart.local','$2a$10$CyWLy7vV21C8j3glOo4xHO.FMA.GQGuVGEWutORTlKB0.xkForofu','SELLER');

-- Insert sample buyer for testing
-- Password: password123 (BCrypt hashed)
INSERT INTO users(email,password,role) VALUES ('buyer@greencart.local','$2a$10$CyWLy7vV21C8j3glOo4xHO.FMA.GQGuVGEWutORTlKB0.xkForofu','BUYER');

-- Sample products
INSERT INTO products(name,description,price,stock,tags,seller_id,location) VALUES
('Local Organic Apples','Fresh organic apples from local farmers',3.50,50,'Organic,Local',2,'Boston, MA'),
('Reusable Bamboo Cutlery Set','Eco-friendly cutlery made from bamboo',12.99,100,'Low-Packaging,Sustainable',2,'Boston, MA'),
('Fair-Trade Coffee Beans','Medium roast fair-trade coffee',15.00,30,'Fair-Trade,Imported',2,'New York, NY');
