package com.it211_ss20_01.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String username;

    private String password;
}