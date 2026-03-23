package com.example.blogcms.service;

import com.example.blogcms.common.PageResult;
import com.example.blogcms.entity.Article;
import com.example.blogcms.entity.ArticleLike;
import com.example.blogcms.entity.User;
import com.example.blogcms.util.CsvUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleService {

    private static final String ARTICLE_CSV = "articles.csv";
    private static final String LIKE_CSV = "likes.csv";

    @Autowired
    private UserService userService;

    public Article createArticle(String title, String content, Long authorId) {
        User author = userService.getUserById(authorId);
        if (author == null) {
            return null;
        }

        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        
        Article article = new Article();
        article.setId(CsvUtil.getNextId(articles));
        article.setTitle(title);
        article.setContent(content);
        article.setAuthorId(authorId);
        article.setAuthorName(author.getUsername());
        article.setCreateTime(CsvUtil.getCurrentTime());
        article.setUpdateTime(CsvUtil.getCurrentTime());
        article.setViewCount(0);
        article.setLikeCount(0);

        articles.add(article);
        CsvUtil.writeCsv(articles, ARTICLE_CSV);
        return article;
    }

    public Article updateArticle(Long id, String title, String content, Long userId) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        
        for (int i = 0; i < articles.size(); i++) {
            Article article = articles.get(i);
            if (article.getId().equals(id)) {
                if (!article.getAuthorId().equals(userId)) {
                    return null;
                }
                article.setTitle(title);
                article.setContent(content);
                article.setUpdateTime(CsvUtil.getCurrentTime());
                CsvUtil.writeCsv(articles, ARTICLE_CSV);
                return article;
            }
        }
        return null;
    }

    public boolean deleteArticle(Long id, Long userId) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        
        for (int i = 0; i < articles.size(); i++) {
            Article article = articles.get(i);
            if (article.getId().equals(id)) {
                if (!article.getAuthorId().equals(userId)) {
                    return false;
                }
                articles.remove(i);
                CsvUtil.writeCsv(articles, ARTICLE_CSV);
                return true;
            }
        }
        return false;
    }

    public Article getArticleById(Long id) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        
        for (Article article : articles) {
            if (article.getId().equals(id)) {
                article.setViewCount(article.getViewCount() + 1);
                CsvUtil.writeCsv(articles, ARTICLE_CSV);
                return article;
            }
        }
        return null;
    }

    public PageResult<Article> listArticles(int pageNum, int pageSize, String keyword) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        
        List<Article> filtered = articles;
        if (keyword != null && !keyword.isEmpty()) {
            filtered = articles.stream()
                    .filter(a -> a.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
        }

        int total = filtered.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        
        List<Article> pageList = fromIndex >= total ? new ArrayList<>() : filtered.subList(fromIndex, toIndex);

        return new PageResult<>(pageList, total, pageNum, pageSize);
    }

    public boolean likeArticle(Long articleId, Long userId) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        List<ArticleLike> likes = CsvUtil.readCsv(ArticleLike.class, LIKE_CSV);

        for (ArticleLike like : likes) {
            if (like.getArticleId().equals(articleId) && like.getUserId().equals(userId)) {
                return false;
            }
        }

        ArticleLike newLike = new ArticleLike();
        newLike.setId(CsvUtil.getNextId(likes));
        newLike.setArticleId(articleId);
        newLike.setUserId(userId);
        newLike.setCreateTime(CsvUtil.getCurrentTime());
        likes.add(newLike);
        CsvUtil.writeCsv(likes, LIKE_CSV);

        for (Article article : articles) {
            if (article.getId().equals(articleId)) {
                article.setLikeCount(article.getLikeCount() + 1);
                CsvUtil.writeCsv(articles, ARTICLE_CSV);
                break;
            }
        }

        return true;
    }

    public boolean unlikeArticle(Long articleId, Long userId) {
        List<Article> articles = CsvUtil.readCsv(Article.class, ARTICLE_CSV);
        List<ArticleLike> likes = CsvUtil.readCsv(ArticleLike.class, LIKE_CSV);

        for (int i = 0; i < likes.size(); i++) {
            ArticleLike like = likes.get(i);
            if (like.getArticleId().equals(articleId) && like.getUserId().equals(userId)) {
                likes.remove(i);
                CsvUtil.writeCsv(likes, LIKE_CSV);

                for (Article article : articles) {
                    if (article.getId().equals(articleId)) {
                        article.setLikeCount(Math.max(0, article.getLikeCount() - 1));
                        CsvUtil.writeCsv(articles, ARTICLE_CSV);
                        break;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean isLiked(Long articleId, Long userId) {
        List<ArticleLike> likes = CsvUtil.readCsv(ArticleLike.class, LIKE_CSV);
        for (ArticleLike like : likes) {
            if (like.getArticleId().equals(articleId) && like.getUserId().equals(userId)) {
                return true;
            }
        }
        return false;
    }
}
