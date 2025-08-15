package com.lcwd.electronic.store.validate;


import jakarta.validation.Constraint;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = ImageValidator.class)
public @interface  ImageNameValid {

    //error message
    String message() default "Invalid image name !!";

    //represents group of constraints
    Class<?>[] groups() default {};

    //additonal information about annotation
    Class<?>[] payload() default {};
}
