package com.scaler.productcatalogserviceevening.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthUserDto {
    private Long id;
    private String email;
    private String role;
}
// sign up - (input)AUthReqDto ->  (output)UserDto
// login - (input)AuthReqDto -> (output) LoginResponseDto