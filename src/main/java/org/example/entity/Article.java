package org.example.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Article {
    private Long id;
    private String title;
    private  String summary;//概述
    private  String content;
    private String coverImage;
    private Long categoryId;//类别
    private Long authorId;
    private Integer viewCount;
    private Integer deleted;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
