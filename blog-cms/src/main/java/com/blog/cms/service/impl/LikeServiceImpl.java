package com.blog.cms.service.impl;

import com.blog.cms.entity.Article;
import com.blog.cms.entity.ArticleLike;
import com.blog.cms.service.ArticleService;
import com.blog.cms.service.LikeService;
import com.blog.cms.util.CsvStorageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LikeServiceImpl implements LikeService {

    private static final String LIKE_FILE = "article_likes.csv";
    private static final String ARTICLE_FILE = "articles.csv";

    @Autowired
    private CsvStorageUtil csvStorageUtil;

    @Autowired
    private ArticleService articleService;

    @Override
    public boolean like(Long articleId, Long userId) {
        if (hasLiked(articleId, userId)) {
            return false;
        }

        ArticleLike like = new ArticleLike();
        like.setId(csvStorageUtil.getNextId(LIKE_FILE, ArticleLike.class));
        like.setArticleId(articleId);
        like.setUserId(userId);
        like.setCreateTime(LocalDateTime.now());

        csvStorageUtil.save(LIKE_FILE, like);

        Article article = articleService.findById(articleId);
        if (article != null) {
            article.setLikeCount(article.getLikeCount() + 1);
            csvStorageUtil.update(ARTICLE_FILE, article, articleId);
        }

        return true;
    }

    @Override
    public boolean unlike(Long articleId, Long userId) {
        ArticleLike like = csvStorageUtil.findOneBy(LIKE_FILE, ArticleLike.class,
                l -> l.getArticleId().equals(articleId) && l.getUserId().equals(userId));

        if (like == null) {
            return false;
        }

        csvStorageUtil.delete(LIKE_FILE, ArticleLike.class, like.getId());

        Article article = articleService.findById(articleId);
        if (article != null && article.getLikeCount() > 0) {
            article.setLikeCount(article.getLikeCount() - 1);
            csvStorageUtil.update(ARTICLE_FILE, article, articleId);
        }

        return true;
    }

    @Override
    public boolean hasLiked(Long articleId, Long userId) {
        return csvStorageUtil.findOneBy(LIKE_FILE, ArticleLike.class,
                l -> l.getArticleId().equals(articleId) && l.getUserId().equals(userId)) != null;
    }

    @Override
    public int countByArticleId(Long articleId) {
        return csvStorageUtil.findBy(LIKE_FILE, ArticleLike.class,
                l -> l.getArticleId().equals(articleId)).size();
    }
}
