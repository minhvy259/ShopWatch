package model;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private List<Item> items;
    private String couponCode;
    private double additionalDiscount;

    public Cart() {
        items = new ArrayList<>();
    }

    public List<Item> getItems() {
        return items;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public double getAdditionalDiscount() {
        return additionalDiscount;
    }

    public void setAdditionalDiscount(double additionalDiscount) {
        this.additionalDiscount = additionalDiscount;
    }

    private Item getItemById(int id) {
        for (Item i : items) {
            if (i.getProduct().getId() == id) {
                return i;
            }
        }
        return null;
    }

    public int getQuantityById(int id) {
        return getItemById(id).getQuantity();
    }

    // Add item to cart
    public void addItem(Item t) {
        if (getItemById(t.getProduct().getId()) != null) {
            Item i = getItemById(t.getProduct().getId());
            i.setQuantity(i.getQuantity() + t.getQuantity());
        } else {
            items.add(t);
        }
    }

    // Remove item from cart
    public void removeItem(int id) {
        if (getItemById(id) != null) {
            items.remove(getItemById(id));
        }
    }

    // Get total money
    public double getTotalMoney() {
        double t = 0;
        for (Item i : items) {
            t += i.getQuantity() * i.getPrice();
        }
        return Math.max(0, t - additionalDiscount);
    }

    public double getTotalOriginalMoney() {
        double t = 0;
        for (Item i : items) {
            t += i.getQuantity() * i.getProduct().getOriginalPrice();
        }
        return t;
    }

    public double getTotalDiscount() {
        return (getTotalOriginalMoney() - getTotalMoney());
    }
}
