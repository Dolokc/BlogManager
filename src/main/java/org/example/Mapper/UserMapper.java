package org.example.Mapper;

import jakarta.validation.constraints.NotBlank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.User;

@Mapper
public interface UserMapper {

    @Select("select id, username, password from user where username = #{username}")
    User findByName(@NotBlank(message = "用户名不能为空") String username);

    @Select("select * from user where id = #{userId}")
    User findById(Long userId);

    @Select("select username from user where id = #{userId}")
    String getNameById(Long userId);
}
