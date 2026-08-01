package org.example.Mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleTagMapper {
    @Insert("insert into article_tag(article_id, tag_id) values(#{articleId}, #{tagId})")
    void insert(@Param("articleId") Long articleId,@Param("tagId") Long tagId);

    @Delete("delete from article_tag where article_id = #{articleId}")
    void deleteByArticleId(@Param("articleId") Long articleId);

    @Select("select id from article_tag where tag_id=#{id}")
    List<Long> findByTagId(Long id);
}
