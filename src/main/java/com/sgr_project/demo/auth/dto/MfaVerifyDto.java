package com.sgr_project.demo.auth.dto;

import lombok.Data;

@Data
public class MfaVerifyDto {
    private String correo;
    private String mfaCode;
}
