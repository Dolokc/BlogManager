package org.example.Mapper;

import org.apache.ibatis.annotations.*;
import org.example.dto.ArticleDetail;
import org.example.entity.Article;

import java.util.List;

@Mapper
public interface ArticleMapper {
    @Insert("insert into article" +
            " (title,summary,content,cover_image,category_id,author_id,view_count,deleted,create_time,update_time)" +
            "values ( #{title},#{summary},#{content},#{coverImage},\n#{categoryId},#{authorId},#{viewCount},#{deleted},NOW(),NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Article article);

    @Select("""
            select
                title,
                summary,
                content,
                cover_image as coverImage,
                view_count as viewCount,
                update_time as updateTime
            from article
            where id = #{id} and deleted = 0
            """)
    ArticleDetail findById(Long id);

    //@Update("update article set title=#{title},summary=#{summary},content=#{conten},cover_image=#{coverImage},view_count=#{viewCount},update_time=NOW() where id=#{id}")
    void update(Long id, ArticleDetail detail);

    @Update("update article set deleted = #{deleted} where id = #{id}")
    void changeExist(Integer deleted,Long id);

    @Select("select * from article where deleted=#{deleted}")
    List<Article> findAll(Integer deleted);

    @Delete("delete from article where id = #{id}")
    void delete(Long id);

    @Select("select * from article where category_id=#{id}")
    List<Long> findByCategoryId(Long id);
}
