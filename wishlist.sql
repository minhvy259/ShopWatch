-- Wishlist Table Implementation
USE ShopWatchDB;
GO

IF OBJECT_ID('Wishlist', 'U') IS NOT NULL DROP TABLE Wishlist;
GO

CREATE TABLE Wishlist (
    id INT PRIMARY KEY IDENTITY(1,1),
    account_id INT NOT NULL,
    product_id INT NOT NULL,
    added_date DATETIME DEFAULT GETDATE(),
    CONSTRAINT FK_Wishlist_Account FOREIGN KEY (account_id) REFERENCES Account(id),
    CONSTRAINT FK_Wishlist_Product FOREIGN KEY (product_id) REFERENCES Product(id),
    CONSTRAINT UQ_Wishlist_User_Product UNIQUE (account_id, product_id)
);
GO
