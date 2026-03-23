package com.example.blogcms;

import com.example.blogcms.common.PageResult;
import com.example.blogcms.entity.Article;
import com.example.blogcms.entity.User;
import com.example.blogcms.service.ArticleService;
import com.example.blogcms.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private UserService userService;

    private User testUser;
    private static final String TEST_USER = "testauthor";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_EMAIL = "author@example.com";

    @BeforeEach
    void setUp() {
        cleanCsvFiles();
        testUser = userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
    }

    @AfterEach
    void tearDown() {
        cleanCsvFiles();
    }

    private void cleanCsvFiles() {
        new File("data/users.csv").delete();
        new File("data/articles.csv").delete();
        new File("data/likes.csv").delete();
    }

    @Test
    void testCreateArticle() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        assertNotNull(article);
        assertEquals("Test Title", article.getTitle());
        assertEquals("Test Content", article.getContent());
        assertEquals(testUser.getId(), article.getAuthorId());
        assertEquals(TEST_USER, article.getAuthorName());
        assertEquals(0, article.getViewCount());
        assertEquals(0, article.getLikeCount());
    }

    @Test
    void testCreateArticleWithInvalidAuthor() {
        Article article = articleService.createArticle("Test Title", "Test Content", 999L);
        assertNull(article);
    }

    @Test
    void testUpdateArticle() {
        Article article = articleService.createArticle("Original Title", "Original Content", testUser.getId());
        Article updatedArticle = articleService.updateArticle(article.getId(), "Updated Title", "Updated Content", testUser.getId());
        assertNotNull(updatedArticle);
        assertEquals("Updated Title", updatedArticle.getTitle());
        assertEquals("Updated Content", updatedArticle.getContent());
    }

    @Test
    void testUpdateArticleNotAuthor() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        Article updatedArticle = articleService.updateArticle(article.getId(), "Updated Title", "Updated Content", 999L);
        assertNull(updatedArticle);
    }

    @Test
    void testDeleteArticle() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        boolean deleted = articleService.deleteArticle(article.getId(), testUser.getId());
        assertTrue(deleted);
        Article foundArticle = articleService.getArticleById(article.getId());
        assertNull(foundArticle);
    }

    @Test
    void testDeleteArticleNotAuthor() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        boolean deleted = articleService.deleteArticle(article.getId(), 999L);
        assertFalse(deleted);
    }

    @Test
    void testGetArticleById() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        Article foundArticle = articleService.getArticleById(article.getId());
        assertNotNull(foundArticle);
        assertEquals("Test Title", foundArticle.getTitle());
        assertEquals(1, foundArticle.getViewCount());
    }

    @Test
    void testListArticles() {
        for (int i = 1; i <= 15; i++) {
            articleService.createArticle("Title " + i, "Content " + i, testUser.getId());
        }

        PageResult<Article> page1 = articleService.listArticles(1, 10, null);
        assertEquals(15, page1.getTotal());
        assertEquals(1, page1.getPageNum());
        assertEquals(10, page1.getPageSize());
        assertEquals(10, page1.getRecords().size());

        PageResult<Article> page2 = articleService.listArticles(2, 10, null);
        assertEquals(5, page2.getRecords().size());
    }

    @Test
    void testSearchArticles() {
        articleService.createArticle("Java Tutorial", "Learn Java", testUser.getId());
        articleService.createArticle("Python Guide", "Learn Python", testUser.getId());
        articleService.createArticle("Spring Boot Tips", "Spring Boot Content", testUser.getId());

        PageResult<Article> result = articleService.listArticles(1, 10, "Java");
        assertEquals(1, result.getTotal());
        assertEquals("Java Tutorial", result.getRecords().get(0).getTitle());
    }

    @Test
    void testLikeArticle() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        boolean liked = articleService.likeArticle(article.getId(), 2L);
        assertTrue(liked);

        Article likedArticle = articleService.getArticleById(article.getId());
        assertEquals(1, likedArticle.getLikeCount());
    }

    @Test
    void testLikeArticleTwice() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        articleService.likeArticle(article.getId(), 2L);
        boolean liked = articleService.likeArticle(article.getId(), 2L);
        assertFalse(liked);
    }

    @Test
    void testUnlikeArticle() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        articleService.likeArticle(article.getId(), 2L);
        boolean unliked = articleService.unlikeArticle(article.getId(), 2L);
        assertTrue(unliked);

        Article unlikedArticle = articleService.getArticleById(article.getId());
        assertEquals(0, unlikedArticle.getLikeCount());
    }

    @Test
    void testIsLiked() {
        Article article = articleService.createArticle("Test Title", "Test Content", testUser.getId());
        assertFalse(articleService.isLiked(article.getId(), 2L));
        articleService.likeArticle(article.getId(), 2L);
        assertTrue(articleService.isLiked(article.getId(), 2L));
    }
}
