package com.sgr_project.demo.auth.dto;

import lombok.Data;

@Data
public class AuthRequestDto {
    private String correo;
    private String password;
}
