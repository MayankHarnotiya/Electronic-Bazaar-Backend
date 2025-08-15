package com.lcwd.electronic.store.controllers;

import com.lcwd.electronic.store.dtos.AddItemsToCartRequest;
import com.lcwd.electronic.store.dtos.ApiResponseMessage;
import com.lcwd.electronic.store.dtos.CartDto;
import com.lcwd.electronic.store.services.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carts")
public class CartController {

    @Autowired
    private CartService cartService;

    //add items to cart
    @PostMapping("/{userId}")
    public ResponseEntity<CartDto> addItemToCart(@RequestBody AddItemsToCartRequest request,@PathVariable String userId) {
     CartDto cartDto=  cartService.addItemsToCart(userId, request);
     return ResponseEntity.ok().body(cartDto);
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    public ResponseEntity<ApiResponseMessage> removeItemFromCart(@PathVariable int itemId,@PathVariable String userId)
    {
      cartService.removeItemFromCart(userId,itemId);
    ApiResponseMessage responseMessage=  ApiResponseMessage.builder().message("Item removed successfully").success(true).status(HttpStatus.OK).build();
    return ResponseEntity.ok().body(responseMessage);
    }

    //clear Cart
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponseMessage> clearCart(@PathVariable String userId)
    {
        cartService.clearCart(userId);
        ApiResponseMessage responseMessage=  ApiResponseMessage.builder().message("Now Cart is Blank").success(true).status(HttpStatus.OK).build();
        return ResponseEntity.ok().body(responseMessage);
    }

    //Get Cart
    @GetMapping("/{userId}")
    public ResponseEntity<CartDto> getCart(@PathVariable String userId)
    {
      CartDto cartDto=cartService.getCartByUser(userId);
      return ResponseEntity.ok().body(cartDto);
    }



}
