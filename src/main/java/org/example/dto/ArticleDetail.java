package org.example.dto;
import lombok.Data;
import org.example.entity.Tag;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleDetail {
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private Integer viewCount;
    private LocalDateTime updateTime;
    private List<Tag> tags;
}
