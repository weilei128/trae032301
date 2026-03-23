package com.blog.cms;

import com.blog.cms.entity.Article;
import com.blog.cms.entity.User;
import com.blog.cms.service.CsvDataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class BlogCmsApplicationTests {

    @Autowired
    private CsvDataService csvDataService;

    @Test
    void contextLoads() {
        assertNotNull(csvDataService);
    }

    @Test
    void testUserOperations() {
        // 创建测试用户
        User user = new User();
        user.setUsername("testuser" + System.currentTimeMillis());
        user.setPassword("testpass");
        user.setNickname("Test User");

        // 插入用户
        int result = csvDataService.insertUser(user);
        assertEquals(1, result);

        // 查询用户
        User foundUser = csvDataService.findUserByUsername(user.getUsername());
        assertNotNull(foundUser);
        assertEquals(user.getUsername(), foundUser.getUsername());
        assertEquals(user.getNickname(), foundUser.getNickname());

        // 更新用户
        foundUser.setNickname("Updated Name");
        int updateResult = csvDataService.updateUser(foundUser);
        assertEquals(1, updateResult);

        User updatedUser = csvDataService.findUserById(foundUser.getId());
        assertEquals("Updated Name", updatedUser.getNickname());

        // 删除用户
        int deleteResult = csvDataService.deleteUser(foundUser.getId());
        assertEquals(1, deleteResult);

        User deletedUser = csvDataService.findUserById(foundUser.getId());
        assertNull(deletedUser);
    }

    @Test
    void testArticleOperations() {
        // 创建测试用户
        User user = new User();
        user.setUsername("articleuser" + System.currentTimeMillis());
        user.setPassword("testpass");
        user.setNickname("Article User");
        csvDataService.insertUser(user);
        User savedUser = csvDataService.findUserByUsername(user.getUsername());

        // 创建测试文章
        Article article = new Article();
        article.setTitle("Test Article Title");
        article.setContent("This is a test article content.");
        article.setAuthorId(savedUser.getId());
        article.setAuthorName(savedUser.getNickname());

        // 插入文章
        int result = csvDataService.insertArticle(article);
        assertEquals(1, result);
        assertNotNull(article.getId());

        // 查询文章
        Article foundArticle = csvDataService.findArticleById(article.getId());
        assertNotNull(foundArticle);
        assertEquals(article.getTitle(), foundArticle.getTitle());
        assertEquals(article.getContent(), foundArticle.getContent());

        // 更新文章
        foundArticle.setTitle("Updated Title");
        foundArticle.setContent("Updated content.");
        int updateResult = csvDataService.updateArticle(foundArticle);
        assertEquals(1, updateResult);

        Article updatedArticle = csvDataService.findArticleById(foundArticle.getId());
        assertEquals("Updated Title", updatedArticle.getTitle());

        // 测试浏览量
        int viewResult = csvDataService.incrementArticleViewCount(article.getId());
        assertEquals(1, viewResult);
        Article viewedArticle = csvDataService.findArticleById(article.getId());
        assertEquals(1, viewedArticle.getViewCount());

        // 测试点赞
        int likeResult = csvDataService.incrementArticleLikeCount(article.getId());
        assertEquals(1, likeResult);
        Article likedArticle = csvDataService.findArticleById(article.getId());
        assertEquals(1, likedArticle.getLikeCount());

        // 搜索文章
        List<Article> searchResults = csvDataService.findArticlesByTitleLike("Updated");
        assertFalse(searchResults.isEmpty());

        // 根据作者查询
        List<Article> authorArticles = csvDataService.findArticlesByAuthorId(savedUser.getId());
        assertFalse(authorArticles.isEmpty());

        // 删除文章
        int deleteResult = csvDataService.deleteArticle(article.getId());
        assertEquals(1, deleteResult);

        // 清理测试用户
        csvDataService.deleteUser(savedUser.getId());
    }

    @Test
    void testLikeOperations() {
        // 创建测试用户
        User user = new User();
        user.setUsername("likeuser" + System.currentTimeMillis());
        user.setPassword("testpass");
        user.setNickname("Like User");
        csvDataService.insertUser(user);
        User savedUser = csvDataService.findUserByUsername(user.getUsername());

        // 创建测试文章
        Article article = new Article();
        article.setTitle("Like Test Article");
        article.setContent("Content for like test.");
        article.setAuthorId(savedUser.getId());
        article.setAuthorName(savedUser.getNickname());
        csvDataService.insertArticle(article);
        Article savedArticle = csvDataService.findArticlesByAuthorId(savedUser.getId()).get(0);

        // 测试点赞
        com.blog.cms.entity.Like like = new com.blog.cms.entity.Like();
        like.setUserId(savedUser.getId());
        like.setArticleId(savedArticle.getId());

        int insertResult = csvDataService.insertLike(like);
        assertEquals(1, insertResult);

        // 检查点赞是否存在
        boolean exists = csvDataService.existsLike(savedUser.getId(), savedArticle.getId());
        assertTrue(exists);

        // 查询点赞
        com.blog.cms.entity.Like foundLike = csvDataService.findLikeByUserIdAndArticleId(savedUser.getId(), savedArticle.getId());
        assertNotNull(foundLike);

        // 删除点赞
        int deleteResult = csvDataService.deleteLikeByUserIdAndArticleId(savedUser.getId(), savedArticle.getId());
        assertEquals(1, deleteResult);

        boolean existsAfterDelete = csvDataService.existsLike(savedUser.getId(), savedArticle.getId());
        assertFalse(existsAfterDelete);

        // 清理
        csvDataService.deleteArticle(savedArticle.getId());
        csvDataService.deleteUser(savedUser.getId());
    }
}
