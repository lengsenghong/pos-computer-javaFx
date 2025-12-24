package com.num.edu.pos_computer_num.service;

import com.num.edu.pos_computer_num.model.CartItem;
import java.util.ArrayList;
import java.util.List;

/**
 * CartService - CORRECTED VERSION
 * Singleton service for managing shopping cart
 * NOTE: Customer creation moved to CustomerDAO
 */
public class CartService {
    private static CartService instance;
    private final List<CartItem> cartItems;

    private CartService() {
        cartItems = new ArrayList<>();
    }

    public static CartService getInstance() {
        if (instance == null) {
            instance = new CartService();
        }
        return instance;
    }

    /**
     * Get all cart items
     */
    public List<CartItem> getItems() {
        return new ArrayList<>(cartItems);
    }

    /**
     * Add an item to cart or update quantity if exists
     */
    public void addItem(CartItem item) {
        for (CartItem cartItem : cartItems) {
            if (cartItem.getProductId() == item.getProductId()) {
                int newQuantity = cartItem.getQuantity() + item.getQuantity();
                if (newQuantity <= item.getProductStock()) {
                    cartItem.setQuantity(newQuantity);
                    return;
                }
            }
        }
        cartItems.add(item);
    }

    /**
     * Update item quantity
     */
    public void updateQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            removeItem(productId);
            return;
        }

        for (CartItem item : cartItems) {
            if (item.getProductId() == productId) {
                if (quantity <= item.getProductStock()) {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }

    /**
     * Remove item from cart
     */
    public void removeItem(int productId) {
        cartItems.removeIf(item -> item.getProductId() == productId);
    }

    /**
     * Clear all items from cart
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * Get total number of items in cart
     */
    public int getItemCount() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Get subtotal of all items
     */
    public double getSubtotal() {
        return cartItems.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum();
    }

    /**
     * Check if the cart is empty
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Get cart item by product ID
     */
    public CartItem getItem(int productId) {
        return cartItems.stream()
                .filter(item -> item.getProductId() == productId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Get tax (10% of subtotal)
     */
    public double getTax() {
        return getSubtotal() * 0.10;
    }

    /**
     * Get total (subtotal and tax)
     */
    public double getTotal() {
        return getSubtotal() + getTax();
    }

    /**
     * Get cart items (alias for getItems for CartController compatibility)
     */
    public List<CartItem> getCartItems() {
        return getItems();
    }
}