package com.lcwd.electronic.store.controllers;

import com.lcwd.electronic.store.dtos.ApiResponseMessage;
import com.lcwd.electronic.store.dtos.CreateOrderRequest;
import com.lcwd.electronic.store.dtos.OrderDto;
import com.lcwd.electronic.store.dtos.PageableResponse;
import com.lcwd.electronic.store.entities.User;
import com.lcwd.electronic.store.services.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody CreateOrderRequest createOrderRequest) {
     OrderDto orderDto = orderService.createOrder(createOrderRequest);
     return new ResponseEntity<>(orderDto, HttpStatus.CREATED);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<ApiResponseMessage> updateOrder(@PathVariable String orderId) {

       orderService.removeOrder(orderId);
     ApiResponseMessage apiResponseMessage =ApiResponseMessage.builder().message("order deleted").status(HttpStatus.OK).success(true).build();
     return new ResponseEntity<>(apiResponseMessage, HttpStatus.OK);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<PageableResponse<OrderDto>> getOrdersOfUser(@PathVariable String userId,
                                                                      @RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
                                                                      @RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
                                                                      @RequestParam(value="sortBy",defaultValue = "billingName",required = false) String sortBy,
                                                                      @RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir)
    {
        PageableResponse<OrderDto> response=orderService.getOrdersOfUser(userId,pageNumber,pageSize,sortBy,sortDir);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping
    public ResponseEntity<PageableResponse<OrderDto>> getAllOrders(
                                                                      @RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
                                                                      @RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
                                                                      @RequestParam(value="sortBy",defaultValue = "billingName",required = false) String sortBy,
                                                                      @RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir)
    {
        PageableResponse<OrderDto> response=orderService.getAllOrders(pageNumber,pageSize,sortBy,sortDir);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<OrderDto> updateOrder(@RequestBody OrderDto orderDto,@PathVariable String orderId) {
        OrderDto updatedOrder=orderService.updateOrder(orderDto,orderId);
        return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
    }



}
