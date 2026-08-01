package org.example.Mapper;

import org.apache.ibatis.annotations.*;
import org.example.entity.Tag;

import java.util.List;

@Mapper
public interface TagMapper {
    @Select("""
        select t.*
        from tag t
        join article_tag at on t.id = at.tag_id
        where at.article_id = #{articleId}
        """)
    List<Tag> findAllByArticleId(Long articleId);

    @Select("select * from tag")
    List<Tag> findAll();

    @Select("select * from tag where name=#{name}")
    Tag findByName(String name);

    @Insert("insert into tag (name,create_time) values (#{name},NOW())")
    void add(String name);

    @Update("update tag set name=#{name} where id=#{id}")
    void updateById(Long id, String name);

    @Delete("delete from tag where id=#{id}")
    void deleteById(Long id);
}
