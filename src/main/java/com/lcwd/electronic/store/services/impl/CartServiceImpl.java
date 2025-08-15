package com.lcwd.electronic.store.services.impl;

import com.lcwd.electronic.store.dtos.AddItemsToCartRequest;
import com.lcwd.electronic.store.dtos.CartDto;
import com.lcwd.electronic.store.entities.Cart;
import com.lcwd.electronic.store.entities.CartItem;
import com.lcwd.electronic.store.entities.Product;
import com.lcwd.electronic.store.entities.User;
import com.lcwd.electronic.store.exceptions.BadApiRequest;
import com.lcwd.electronic.store.exceptions.ResourceNotFoundException;
import com.lcwd.electronic.store.repositories.CartItemRepository;
import com.lcwd.electronic.store.repositories.CartRepository;
import com.lcwd.electronic.store.repositories.ProductRepository;
import com.lcwd.electronic.store.repositories.UserRepository;
import com.lcwd.electronic.store.services.CartService;
import com.lcwd.electronic.store.services.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service

public class CartServiceImpl implements CartService {


    @Autowired
    private ProductRepository productRepository;

   @Autowired
   private UserRepository userRepository;

   @Autowired
   private CartRepository cartRepository;

   @Autowired
   private ModelMapper modelMapper;

   @Autowired
   private CartItemRepository cartItemRepository;


   @Override
    public CartDto addItemsToCart(String userId, AddItemsToCartRequest request) {

       int quantity = request.getQuantity();
       String productId = request.getProductId();

       if(quantity <= 0)
       {
           throw new BadApiRequest("Requested quantity is not valid !!");
       }

       //fetch the product
    Product product= productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not found in database !!"));


    //fetch user
        User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found in database !!"));

        Cart cart= null;
        try{
           cart=cartRepository.findByUser(user).get();
        }catch(NoSuchElementException e)
        {
           cart=new Cart();
           cart.setCartId(UUID.randomUUID().toString());
           cart.setCreatedAt(new Date());
        }

        //perform cart operations
        //if cart items already present

        AtomicReference<Boolean> updated=new AtomicReference<>(false);
        List<CartItem> updatedItems = cart.getCartItems();
        updatedItems.stream().map(item->{
           if(item.getProduct().getProductId().equals(productId))
           {
               //item already present in cart
               item.setQuantity(quantity);
               item.setTotalPrice(quantity * product.getDiscountedPrice());
               updated.set(true);
           }
           return item;
        }).collect(Collectors.toList());

        cart.setCartItems(updatedItems);

        //crate new items
      if(!updated.get())
      {
          CartItem cartItem= CartItem.builder().quantity(quantity).totalPrice(quantity * product.getDiscountedPrice()).product(product).cart(cart).build();
          cart.getCartItems().add(cartItem);
      }
       cart.setUser(user);
      Cart updatedCart= cartRepository.save(cart);


        return modelMapper.map(updatedCart, CartDto.class);
    }

    @Override
    public void removeItemFromCart(String UserId, int cartItem) {

    CartItem cartItem1= cartItemRepository.findById(cartItem).orElseThrow(()->new ResourceNotFoundException("Cart Item not found in database !!"));
    cartItemRepository.delete(cartItem1);
    }

    @Override
    public void clearCart(String userId) {
     User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found of given id !!"));
     Cart cart= cartRepository.findByUser(user).orElseThrow(()->new ResourceNotFoundException("Cart of given User not found !!"));
     cart.getCartItems().clear();
     cartRepository.save(cart);
    }

    @Override
    public CartDto getCartByUser(String userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found of given id !!"));
        Cart cart= cartRepository.findByUser(user).orElseThrow(()->new ResourceNotFoundException("Cart of given User not found !!"));
        return modelMapper.map(cart, CartDto.class);
    }
}
