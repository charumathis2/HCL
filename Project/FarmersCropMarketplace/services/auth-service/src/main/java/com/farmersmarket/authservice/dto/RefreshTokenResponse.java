
package com.farmersmarket.authservice.dto;

public class RefreshTokenResponse {

    private String accessToken;
    private String message;

    public RefreshTokenResponse(String accessToken, String message) {
        this.accessToken = accessToken;
        this.message = message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getMessage() {
        return message;
    }
}
