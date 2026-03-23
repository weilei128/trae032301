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
public class ArticleLike {
    @CsvBindByName(column = "id")
    private Long id;
    
    @CsvBindByName(column = "articleId")
    private Long articleId;
    
    @CsvBindByName(column = "userId")
    private Long userId;
    
    @CsvBindByName(column = "createTime")
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
