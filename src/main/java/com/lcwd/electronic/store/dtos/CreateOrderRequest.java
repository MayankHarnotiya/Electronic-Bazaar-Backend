package com.lcwd.electronic.store.dtos;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateOrderRequest {

    //PENDING,DELIVERED,DISPATCHED
    private String orderStatus="PENDING";

    //NOT-PAID,PAID
    private String paymentStatus="NOTPAID";

    @NotBlank(message = "Cart id is required")
    private String cartId;

    @NotBlank(message = "user id is required")
    private String userId;

    @NotBlank(message = "Address is required")
    private String billingAddress;

    @NotBlank(message = "Phone number is required")
    private String billingPhone;

    @NotBlank(message = "Billing name is required")
    private String billingName;

}
