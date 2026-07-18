-- FORCE REBUILD DATABASE SCRIPT
-- PREMIUM LUXURY VERSION

USE ShopWatchDB;
GO

-- 1. Drop tables
IF OBJECT_ID('Product', 'U') IS NOT NULL DROP TABLE Product;
IF OBJECT_ID('Category', 'U') IS NOT NULL DROP TABLE Category;
IF OBJECT_ID('Account', 'U') IS NOT NULL DROP TABLE Account;
GO

-- 2. Category Table
CREATE TABLE Category (
    id INT PRIMARY KEY IDENTITY(1,1),
    name NVARCHAR(100) NOT NULL
);
GO

-- 3. Product Table (Enhanced)
CREATE TABLE Product (
    id INT PRIMARY KEY IDENTITY(1,1),
    name NVARCHAR(255) NOT NULL,
    brand NVARCHAR(100),
    price FLOAT NOT NULL,
    original_price FLOAT,
    description NVARCHAR(MAX),
    image_url NVARCHAR(MAX),
    machine_type NVARCHAR(50), -- Mechanical, Quartz
    material NVARCHAR(50),     -- Leather, Metal
    category_id INT FOREIGN KEY REFERENCES Category(id)
);
GO

-- 4. Account Table
CREATE TABLE Account (
    id INT PRIMARY KEY IDENTITY(1,1),
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    is_admin BIT DEFAULT 0
);
GO

-- 5. Insert Categories
INSERT INTO Category (name) VALUES (N'Men'), (N'Women'), (N'Couple'), (N'Accessories');
GO

-- 6. Insert Premium Products
INSERT INTO Product (name, brand, price, original_price, description, image_url, machine_type, material, category_id) VALUES 
(N'Classic Fusion', N'HUBLOT', 15000000, 18000000, N'Luxurious mechanical watch with leather strap', 'https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&q=80&w=600&h=600', N'Mechanical', N'Leather', 1),
(N'Lady-Datejust', N'ROLEX', 25000000, 30000000, N'Presidents luxury gold and metal', 'https://images.unsplash.com/photo-1614164185128-e4ec99c436d7?auto=format&fit=crop&q=80&w=600&h=600', N'Mechanical', N'Metal', 2),
(N'Speedmaster', N'OMEGA', 12000000, 15000000, N'Chronograph metal for men', 'https://images.unsplash.com/photo-1547996160-81dfa63595aa?auto=format&fit=crop&q=80&w=600&h=600', N'Mechanical', N'Metal', 1),
(N'Grand Seiko', N'SEIKO', 8000000, 10000000, N'Minimalist quartz with leather', 'https://images.unsplash.com/photo-1524805444758-089113d48a6d?auto=format&fit=crop&q=80&w=600&h=600', N'Quartz', N'Leather', 1),
(N'PRX Powermatic', N'TISSOT', 5000000, 6500000, N'Integrated metal bracelet', 'https://images.unsplash.com/photo-1509048191080-d2984bad6ae5?auto=format&fit=crop&q=80&w=600&h=600', N'Mechanical', N'Metal', 1),
(N'Santos de Cartier', N'CARTIER', 20000000, 24000000, N'Iconic luxury watch', 'https://images.unsplash.com/photo-1622434641406-a158123450f9?auto=format&fit=crop&q=80&w=600&h=600', N'Mechanical', N'Metal', 3);
GO

-- 7. Accounts
INSERT INTO Account (username, password, is_admin) VALUES ('admin', '123456', 1), ('user1', '123456', 0);
GO


