package Java.ecom.coding.controller;


import Java.ecom.coding.dto.AddToCartDto;

import Java.ecom.coding.dto.CheckoutResponseDto;
import Java.ecom.coding.servicetest.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class CartController {
    @Autowired
    private CartService cartService;

    // API to add items to a user's cart
    @PostMapping("/cart/{userid}")
    public String addItemsToCart(@PathVariable Long userid, @RequestBody AddToCartDto addToCartDto){
        return cartService.addItemsToCart(userid, addToCartDto);
    }

    // API to delete an item from the cart
    @DeleteMapping("/delete/{cartItemId}")
    public String deleteCartItem(@PathVariable Long cartItemId) {
        return cartService.deleteItemFromCart(cartItemId);
    }

    // API endpoint to checkout and generate a checkout response for a user
    @GetMapping("/checkout/{userId}")
    public CheckoutResponseDto checkout(@PathVariable Long userId) {
        return cartService.checkout(userId);
    }
}