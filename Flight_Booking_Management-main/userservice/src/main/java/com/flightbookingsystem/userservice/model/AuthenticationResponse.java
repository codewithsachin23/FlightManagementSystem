package com.flightbookingsystem.userservice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AuthenticationResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("message")
    private String message;

    private Long id;
    private String fullName;
    private String email;


    public AuthenticationResponse(String accessToken, String refreshToken, String message,Long id,String fullName,String email) {
        this.accessToken = accessToken;
        this.message = message;
        this.refreshToken = refreshToken;
        this.id=id;
        this.fullName=fullName;
        this.email=email;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getMessage() {
        return message;
    }
}
