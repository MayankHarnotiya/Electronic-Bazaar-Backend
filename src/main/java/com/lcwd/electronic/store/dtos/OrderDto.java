package com.lcwd.electronic.store.dtos;

import com.lcwd.electronic.store.entities.OrderItem;
import com.lcwd.electronic.store.entities.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class OrderDto {

    private String orderId;


    //PENDING,DELIVERED,DISPATCHED
    private String orderStatus="PENDING";

    //NOT-PAID,PAID
    private String paymentStatus="NOTPAID";

    private int orderAmount;

    private String billingAddress;

    private String billingPhone;

    private String billingName;

    private Date orderedDate=new Date();

    private Date deliveredDate;



   // private UserDto userDto;


    private List<OrderItemDto> orderItems=new ArrayList<>();
}
