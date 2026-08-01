package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.example.ToolClass.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

class RemakeHaloApplicationTests {

    @Test
    void token() {
        JwtUtil jwtUtil = new JwtUtil();
        String s = jwtUtil.GetToken(12L, "tom");
        Claims claims = jwtUtil.ParseToken(s);
        System.out.println(jwtUtil.GetUserId(s));
    }
}
