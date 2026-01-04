package com.example.SmartMathProjectBackend.entities.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDto {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private Long id;
    private Boolean isAdmin;


}

