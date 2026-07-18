-- Run this script in your SQL Server database to add order tables
CREATE TABLE Orders (
    id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT,
    total_money FLOAT,
    date DATE,
    shipping_address NVARCHAR(MAX),
    phone VARCHAR(20),
    FOREIGN KEY (account_id) REFERENCES Account(id)
);

CREATE TABLE OrderDetail (
    order_id INT,
    product_id INT,
    quantity INT,
    price FLOAT,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES Orders(id),
    FOREIGN KEY (product_id) REFERENCES Product(id)
);
