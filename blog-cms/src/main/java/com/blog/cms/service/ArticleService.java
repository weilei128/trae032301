package com.blog.cms.service;

import com.blog.cms.dto.ArticleDTO;
import com.blog.cms.dto.PageResult;
import com.blog.cms.entity.Article;
import java.util.List;

public interface ArticleService {
    Article create(ArticleDTO dto, Long authorId);
    Article update(Long id, ArticleDTO dto, Long authorId);
    void delete(Long id, Long authorId);
    Article findById(Long id);
    PageResult<Article> findByPage(int pageNum, int pageSize, String keyword);
    List<Article> findByAuthorId(Long authorId);
    void incrementViewCount(Long id);
}
