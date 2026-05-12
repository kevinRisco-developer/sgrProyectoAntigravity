package com.sgr_project.demo.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDto {
    private String token;
    private boolean requiresMfaSetup;
    private String mfaQrUrl; // base64 image URL to scan with Google Auth
    private String message;
    private boolean mfaRequired;
    private Long userId;
    private Integer role;
}
