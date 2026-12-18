package org.localyzi.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginResponse {
    private String access_token;
    private String refresh_token;
    private String token_type;
    private int expires_in;
    private String scope;
}
