package org.example.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.Category;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Select("select name from category where id = #{id}")
    String getNameById(Long id);

    @Select("select * from category")
    List<Category> findAll();

    @Select("select * from category where name = #{name}")
    Category findByName(String name);

    @Insert("insert into category (name, description, create_time) values (#{name},#{description},NOW())")
    void add(String name, String description);

    void updateById(Long id, String name, String description);

    @Delete("delete from category where id = #{id}")
    void deleteById(Long id);
}
