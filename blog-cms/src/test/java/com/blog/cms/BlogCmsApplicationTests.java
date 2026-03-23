package com.blog.cms;

import com.blog.cms.dto.ArticleDTO;
import com.blog.cms.dto.UserLoginDTO;
import com.blog.cms.dto.UserRegisterDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BlogCmsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static MockHttpSession session;
    private static Long articleId;
    private static Long userId;

    @Test
    @Order(1)
    void test01_Register() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("testuser");
        dto.setPassword("test123");
        dto.setNickname("测试用户");

        MvcResult result = mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        userId = objectMapper.readTree(response).path("data").path("id").asLong();
        assertTrue(userId > 0, "用户ID应该大于0");
        System.out.println("✓ 注册成功, userId=" + userId);
    }

    @Test
    @Order(2)
    void test02_RegisterDuplicate() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("testuser");
        dto.setPassword("test123");

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
        System.out.println("✓ 重复注册检测成功");
    }

    @Test
    @Order(3)
    void test03_LoginSuccess() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("testuser");
        dto.setPassword("test123");

        MvcResult result = mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession();
        assertNotNull(session, "Session不应该为空");
        System.out.println("✓ 登录成功");
    }

    @Test
    @Order(4)
    void test04_LoginWrongPassword() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("testuser");
        dto.setPassword("wrongpassword");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("密码错误"));
        System.out.println("✓ 错误密码检测成功");
    }

    @Test
    @Order(5)
    void test05_CreateArticle() throws Exception {
        ArticleDTO dto = new ArticleDTO();
        dto.setTitle("测试文章标题");
        dto.setContent("这是一篇测试文章的内容，用于验证文章发布功能是否正常工作。");

        MvcResult result = mockMvc.perform(post("/api/article")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("测试文章标题"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        articleId = objectMapper.readTree(response).path("data").path("id").asLong();
        assertTrue(articleId > 0, "文章ID应该大于0");
        System.out.println("✓ 创建文章成功, articleId=" + articleId);
    }

    @Test
    @Order(6)
    void test06_GetArticle() throws Exception {
        mockMvc.perform(get("/api/article/" + articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.article.title").value("测试文章标题"));
        System.out.println("✓ 获取文章详情成功");
    }

    @Test
    @Order(7)
    void test07_ArticleList() throws Exception {
        mockMvc.perform(get("/api/article/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
        System.out.println("✓ 获取文章列表成功");
    }

    @Test
    @Order(8)
    void test08_SearchArticle() throws Exception {
        mockMvc.perform(get("/api/article/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("keyword", "测试"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].title").value("测试文章标题"));
        System.out.println("✓ 搜索文章成功");
    }

    @Test
    @Order(9)
    void test09_UpdateArticle() throws Exception {
        ArticleDTO dto = new ArticleDTO();
        dto.setTitle("更新后的文章标题");
        dto.setContent("更新后的文章内容");

        mockMvc.perform(put("/api/article/" + articleId)
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("更新后的文章标题"));
        System.out.println("✓ 更新文章成功");
    }

    @Test
    @Order(10)
    void test10_LikeArticle() throws Exception {
        mockMvc.perform(post("/api/article/" + articleId + "/like")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/api/article/" + articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.article.likeCount").value(1));
        System.out.println("✓ 点赞文章成功");
    }

    @Test
    @Order(11)
    void test11_UnlikeArticle() throws Exception {
        mockMvc.perform(delete("/api/article/" + articleId + "/like")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        System.out.println("✓ 取消点赞成功");
    }

    @Test
    @Order(12)
    void test12_ViewCount() throws Exception {
        mockMvc.perform(get("/api/article/" + articleId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/article/" + articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.article.viewCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        System.out.println("✓ 阅读次数统计成功");
    }

    @Test
    @Order(13)
    void test13_DeleteArticle() throws Exception {
        mockMvc.perform(delete("/api/article/" + articleId)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/api/article/" + articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("文章不存在"));
        System.out.println("✓ 删除文章成功");
    }

    @Test
    @Order(14)
    void test14_Logout() throws Exception {
        mockMvc.perform(post("/api/user/logout")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        System.out.println("✓ 退出登录成功");
    }

    @Test
    @Order(15)
    void test15_UnauthorizedAccess() throws Exception {
        ArticleDTO dto = new ArticleDTO();
        dto.setTitle("未授权文章");
        dto.setContent("内容");

        mockMvc.perform(post("/api/article")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
        System.out.println("✓ 未授权访问检测成功");
    }
}
