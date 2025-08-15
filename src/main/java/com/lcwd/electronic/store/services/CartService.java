package com.lcwd.electronic.store.services;

import com.lcwd.electronic.store.dtos.AddItemsToCartRequest;
import com.lcwd.electronic.store.dtos.CartDto;

public interface CartService {

    //add Items to cart
    //CASE1: If cart is not available initially to the users then we will create the cart and then add the items.
    //CASE2: If available directly add items to cart

    CartDto addItemsToCart(String userId, AddItemsToCartRequest request);


    //remove Item from cart
    void removeItemFromCart(String UserId,int cartItem);

   void clearCart(String userId);

   CartDto getCartByUser(String userId);

}
