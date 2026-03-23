package com.blog.cms.service.impl;

import com.blog.cms.dto.ArticleDTO;
import com.blog.cms.dto.PageResult;
import com.blog.cms.entity.Article;
import com.blog.cms.service.ArticleService;
import com.blog.cms.service.UserService;
import com.blog.cms.util.CsvStorageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {

    private static final String ARTICLE_FILE = "articles.csv";

    @Autowired
    private CsvStorageUtil csvStorageUtil;

    @Autowired
    private UserService userService;

    @Override
    public Article create(ArticleDTO dto, Long authorId) {
        Article article = new Article();
        article.setId(csvStorageUtil.getNextId(ARTICLE_FILE, Article.class));
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setAuthorId(authorId);
        
        com.blog.cms.entity.User author = userService.findById(authorId);
        article.setAuthorName(author != null ? author.getNickname() : "未知用户");
        
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());

        csvStorageUtil.save(ARTICLE_FILE, article);
        return article;
    }

    @Override
    public Article update(Long id, ArticleDTO dto, Long authorId) {
        Article article = findById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        if (!article.getAuthorId().equals(authorId)) {
            throw new RuntimeException("无权修改此文章");
        }

        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setUpdateTime(LocalDateTime.now());

        csvStorageUtil.update(ARTICLE_FILE, article, id);
        return article;
    }

    @Override
    public void delete(Long id, Long authorId) {
        Article article = findById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        if (!article.getAuthorId().equals(authorId)) {
            throw new RuntimeException("无权删除此文章");
        }

        csvStorageUtil.delete(ARTICLE_FILE, Article.class, id);
    }

    @Override
    public Article findById(Long id) {
        return csvStorageUtil.findById(ARTICLE_FILE, Article.class, id);
    }

    @Override
    public PageResult<Article> findByPage(int pageNum, int pageSize, String keyword) {
        List<Article> allArticles = csvStorageUtil.findAll(ARTICLE_FILE, Article.class);
        
        allArticles.sort(Comparator.comparing(Article::getCreateTime).reversed());

        if (keyword != null && !keyword.trim().isEmpty()) {
            allArticles = allArticles.stream()
                    .filter(a -> a.getTitle().contains(keyword))
                    .collect(Collectors.toList());
        }

        long total = allArticles.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, allArticles.size());

        List<Article> pageData = start < allArticles.size() 
                ? allArticles.subList(start, end) 
                : Collections.emptyList();

        return new PageResult<>(pageData, total, pageNum, pageSize);
    }

    @Override
    public List<Article> findByAuthorId(Long authorId) {
        return csvStorageUtil.findBy(ARTICLE_FILE, Article.class, 
                a -> a.getAuthorId().equals(authorId));
    }

    @Override
    public void incrementViewCount(Long id) {
        Article article = findById(id);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            csvStorageUtil.update(ARTICLE_FILE, article, id);
        }
    }
}
