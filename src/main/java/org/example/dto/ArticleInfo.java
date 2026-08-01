package org.example.dto;

import lombok.Data;
import org.example.entity.Tag;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleInfo {
    private Long id;
    private String title;
    private String summary;
    private String coverImage;
    private Integer viewCount;
    private Integer deleted;
    private Long categoryId;
    private String categoryName;
    private Long authorId;
    private String authorName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<Tag> tags;
}
