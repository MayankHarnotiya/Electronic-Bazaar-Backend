package com.lcwd.electronic.store.services;


import com.lcwd.electronic.store.dtos.CreateOrderRequest;
import com.lcwd.electronic.store.dtos.OrderDto;
import com.lcwd.electronic.store.dtos.PageableResponse;

public interface OrderService {

    //create Order
    OrderDto createOrder(CreateOrderRequest createOrderRequest);

    //Remove Order
    void removeOrder(String orderId);

    //get orders of user
    PageableResponse<OrderDto> getOrdersOfUser(String userId,int pageNumber,int pageSize,String sortBy,String sortDir);

    //get orders
    PageableResponse<OrderDto> getAllOrders(int pageNumber,int pageSize,String sortBy,String sortDir);

    //update
    OrderDto updateOrder(OrderDto orderDto,String orderId);

}
