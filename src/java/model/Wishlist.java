package model;

import java.util.Date;

public class Wishlist {
    private int id;
    private int accountId;
    private int productId;
    private Date addedDate;
    private Product product; // For easy access to product details in JSP

    public Wishlist() {
    }

    public Wishlist(int id, int accountId, int productId, Date addedDate) {
        this.id = id;
        this.accountId = accountId;
        this.productId = productId;
        this.addedDate = addedDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public Date getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(Date addedDate) {
        this.addedDate = addedDate;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
