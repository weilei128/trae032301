package com.blog.cms.service;

import com.blog.cms.entity.Article;
import com.blog.cms.util.PageResult;
import com.blog.cms.util.Result;

import javax.servlet.http.HttpSession;

public interface ArticleService {

    Result<Article> createArticle(Article article, HttpSession session);

    Result<Article> updateArticle(Article article, HttpSession session);

    Result<Void> deleteArticle(Long id, HttpSession session);

    Result<Article> getArticleById(Long id);

    Result<Article> getArticleByIdWithView(Long id, HttpSession session);

    Result<PageResult<Article>> listArticles(Integer pageNum, Integer pageSize);

    Result<PageResult<Article>> searchArticles(String title, Integer pageNum, Integer pageSize);

    Result<PageResult<Article>> listMyArticles(Integer pageNum, Integer pageSize, HttpSession session);
}
