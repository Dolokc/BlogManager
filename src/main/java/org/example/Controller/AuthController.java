package org.example.Controller;

import org.example.Service.AuthService;
import org.example.ToolClass.JwtUtil;
import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.dto.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest loginRequest){
        LoginResponse response = authService.login(loginRequest);
        return Result.success(response);
    }

    @GetMapping("/info")
    public Result info(@RequestHeader(value = "Authorization",required = false)String authorHeader){
        LoginResponse response = authService.check(authorHeader);
        return Result.success(response);
    }
}
