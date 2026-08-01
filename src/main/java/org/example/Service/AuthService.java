package org.example.Service;

import org.example.Mapper.UserMapper;
import org.example.ToolClass.JwtUtil;
import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.ToolClass.BusinessException;
import org.example.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtUtil jwtUtil;

    //登录
    public LoginResponse login(LoginRequest request){
        User user = userMapper.findByName(request.getUsername());
        if(user == null || !request.getPassword().equals(user.getPassword())){
            throw new BusinessException("用户名或密码错误");
        }
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setToken(jwtUtil.GetToken(user.getId(), user.getUsername()));

        return response;
    }

    //检查用户是否存在
    public LoginResponse check(String header){
        if(!StringUtils.hasText(header) || header.startsWith("Bearer ")){
            throw new BusinessException("未登录");
        }
        String token = header.substring(7);
        if(!jwtUtil.ValidataToken(token)){
            throw new BusinessException("登录已过期");
        }
        Long userId = jwtUtil.GetUserId(token);
        return getUserInfo(userId);
    }

    //根据Token，获取用户信息
    public LoginResponse getUserInfo(Long userId){
        User user = userMapper.findById(userId);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setToken(jwtUtil.GetToken(user.getId(), user.getUsername()));

        return response;
    }
}
