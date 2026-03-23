package com.blog.cms.entity;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    @CsvBindByName(column = "id")
    private Long id;
    
    @CsvBindByName(column = "title")
    private String title;
    
    @CsvBindByName(column = "content")
    private String content;
    
    @CsvBindByName(column = "authorId")
    private Long authorId;
    
    @CsvBindByName(column = "authorName")
    private String authorName;
    
    @CsvBindByName(column = "viewCount")
    private Integer viewCount;
    
    @CsvBindByName(column = "likeCount")
    private Integer likeCount;
    
    @CsvBindByName(column = "createTime")
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @CsvBindByName(column = "updateTime")
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
