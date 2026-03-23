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
public class User {
    @CsvBindByName(column = "id")
    private Long id;
    
    @CsvBindByName(column = "username")
    private String username;
    
    @CsvBindByName(column = "password")
    private String password;
    
    @CsvBindByName(column = "nickname")
    private String nickname;
    
    @CsvBindByName(column = "createTime")
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @CsvBindByName(column = "updateTime")
    @CsvDate("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
