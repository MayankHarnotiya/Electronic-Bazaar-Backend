package com.lcwd.electronic.store.services.impl;

import com.lcwd.electronic.store.dtos.CreateOrderRequest;
import com.lcwd.electronic.store.dtos.OrderDto;
import com.lcwd.electronic.store.dtos.PageableResponse;
import com.lcwd.electronic.store.entities.*;
import com.lcwd.electronic.store.exceptions.BadApiRequest;
import com.lcwd.electronic.store.exceptions.ResourceNotFoundException;
import com.lcwd.electronic.store.helper.Helper;
import com.lcwd.electronic.store.repositories.CartRepository;
import com.lcwd.electronic.store.repositories.OrderItemRepository;
import com.lcwd.electronic.store.repositories.OrderRepository;
import com.lcwd.electronic.store.repositories.UserRepository;
import com.lcwd.electronic.store.services.OrderService;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class OrderSeviceImpl implements OrderService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public OrderDto createOrder(CreateOrderRequest orderDto) {
        String userId=orderDto.getUserId();
        String cartId=orderDto.getCartId();
        User user = userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User not found with given id"));
        Cart cart=cartRepository.findById(cartId).orElseThrow(()-> new ResourceNotFoundException("Cart not found with given id"));
        List<CartItem> cartItems=cart.getCartItems();
        if(cartItems.size()<=0){
            throw new BadApiRequest("Cart is empty");
        }

    Order order= Order.builder().billingName(orderDto.getBillingName())
                .billingPhone(orderDto.getBillingPhone())
                .billingAddress(orderDto.getBillingAddress())
                .orderedDate(new Date())
                .deliveredDate(null)
                .paymentStatus(orderDto.getPaymentStatus())
                .orderStatus(orderDto.getOrderStatus())
                .orderId(UUID.randomUUID().toString())
                .user(user)
                .build();

        AtomicReference<Integer> orderAmount=new AtomicReference<>(0);

        List<OrderItem> orderItems=cartItems.stream().map(cartItem -> {
            //cartItem -> orderItem

            OrderItem orderItem=OrderItem.builder()
                    .quantity(cartItem.getQuantity())
                    .product(cartItem.getProduct())
                    .totalPrice(cartItem.getQuantity() * cartItem.getProduct().getDiscountedPrice())
                    .order(order)
                    .build();

            orderAmount.set(orderAmount.get() + orderItem.getTotalPrice());

            return orderItem;
        }).collect(Collectors.toList());
        order.setOrderItems(orderItems);
        order.setOrderAmount(orderAmount.get());
        cart.getCartItems().clear();
        cartRepository.save(cart);
        orderRepository.save(order);
        return this.modelMapper.map(order, OrderDto.class);
    }


    @Override
    public void removeOrder(String orderId) {
      Order order=orderRepository.findById(orderId).orElseThrow(()-> new ResourceNotFoundException("Order not found with given id"));
      orderRepository.delete(order);
    }

    @Override
    public PageableResponse<OrderDto> getOrdersOfUser(String userId, int pageNumber, int pageSize, String sortBy, String sortDir) {
        Sort sort = (sortDir.equalsIgnoreCase("desc")) ? (Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable= PageRequest.of(pageNumber,pageSize,sort);
        User user=userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User not found with given id"));
        Page<Order> page=orderRepository.findByUser(user,pageable);

        // List<Order> orders=orderRepository.findByUser(user);
      // List<OrderDto> orderDtos= orders.stream().map(order -> modelMapper.map(order, OrderDto.class)).collect(Collectors.toList());
       return Helper.getPageableResponse(page,OrderDto.class);
    }

    @Override
    public PageableResponse<OrderDto> getAllOrders( int pageNumber, int pageSize, String sortBy, String sortDir) {
        Sort sort = (sortDir.equalsIgnoreCase("desc")) ? (Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable= PageRequest.of(pageNumber,pageSize,sort);
        Page<Order> page=orderRepository.findAll(pageable);
        return Helper.getPageableResponse(page,OrderDto.class);
    }

    @Override
    public OrderDto updateOrder(OrderDto orderDto, String orderId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()-> new ResourceNotFoundException("Order not found with given id"));
        order.setOrderStatus(orderDto.getOrderStatus());
        order.setPaymentStatus(orderDto.getPaymentStatus());
        order.setDeliveredDate(new Date());
        Order savedOrder=orderRepository.save(order);

        return new ModelMapper().map(savedOrder, OrderDto.class);
    }
}
