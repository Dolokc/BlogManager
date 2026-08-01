package org.example.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long UserId;
    private String username;
    private String nickname;
    private String avatar;
}
