package  Java.ecom.coding.servicetest;


import Java.ecom.coding.dto.AddToCartDto;
import Java.ecom.coding.dto.CartItemDto;
import Java.ecom.coding.dto.CheckoutResponseDto;
import Java.ecom.coding.model.Cart;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.CartRepo;
import Java.ecom.coding.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    // Autowire the repositories for cart and product operations
    @Autowired
    private CartRepo cartRepo;

    @Autowired
    private ProductRepo productRepo;

    // Method to add items to the cart based on user ID and cart item details
    public String addItemsToCart(long userid, AddToCartDto addToCartDto) {
        // Retrieve product information using the product name from the DTO
        Product product = productRepo.findByProductName(addToCartDto.getProductName());

        // Check if the product exists; if not, return a not-found message
        if (product == null) {
            return "Product not found!";
        }

        // Verify if the available quantity is sufficient for the requested amount
        if (product.getQuantity() < addToCartDto.getQuantity()) {
            return "Insufficient stock available!";
        }

        // If available quantity exceeds the requested quantity, proceed with adding to cart
        if (product.getQuantity() > addToCartDto.getQuantity()) {
            // Create a new Cart object and set its attributes from the provided DTO and product details
            Cart cart = new Cart();
            cart.setUserId(userid);
            cart.setProductName(product.getProductName());
            cart.setQuantity(addToCartDto.getQuantity());
            cart.setPrice(product.getPrice() * addToCartDto.getQuantity()); // Calculate total price

            // Save the new cart item to the cart repository
            cartRepo.save(cart);

            // Update the product stock by deducting the ordered quantity and save the changes
            product.setQuantity(product.getQuantity() - addToCartDto.getQuantity());
            productRepo.save(product);

            return "Item added to cart successfully!";
        } else {
            // Throw an exception if the product quantity does not meet expected conditions
            throw new IllegalArgumentException("Not able to add product");
        }
    }

    // Method to delete a cart item using its unique cart item ID
    public String deleteItemFromCart(Long cartItemId) {
        // Check if the cart item exists; if it doesn't, throw an exception
        if (!cartRepo.existsById(cartItemId)) {
            throw new IllegalArgumentException("Cart item not found");
        }
        // Delete the cart item by its ID from the cart repository
        cartRepo.deleteById(cartItemId);
        return "Cart item deleted successfully!";
    }

    // Method to checkout a user's cart, returning a detailed checkout response DTO
    public CheckoutResponseDto checkout(long userId) {
        // Retrieve all cart items for the specified user
        List<Cart> cartItems = cartRepo.findByUserId(userId);
        // Initialize a list to hold the DTOs for each cart item
        List<CartItemDto> itemsDto = new ArrayList<>();
        // Initialize a variable to keep track of the total price of items in the cart
        double total = 0.0;

        // Loop through each cart item to convert it into a CartItemDto and accumulate the total price
        for (Cart cart : cartItems) {
            CartItemDto itemDto = new CartItemDto();
            itemDto.setCartItemId(cart.getId());
            itemDto.setProductName(cart.getProductName());
            itemDto.setQuantity(cart.getQuantity());
            itemDto.setPrice(cart.getPrice());

            // Accumulate the total price for checkout
            total += cart.getPrice();
            itemsDto.add(itemDto);
        }

        // Create the checkout response DTO and set its items list and total price
        CheckoutResponseDto response = new CheckoutResponseDto();
        response.setItems(itemsDto);
        response.setTotalPrice(total);
        return response;
    }
}