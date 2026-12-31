package com.ecommerce.user.dtos;

import com.ecommerce.user.models.UserRole;
import lombok.Data;

@Data
public class UserResponseDto {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UserRole role;
    private AddressDto address;
}
