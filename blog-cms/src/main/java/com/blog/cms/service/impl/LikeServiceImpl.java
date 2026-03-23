package com.blog.cms.service.impl;

import com.blog.cms.entity.Like;
import com.blog.cms.entity.User;
import com.blog.cms.service.CsvDataService;
import com.blog.cms.service.LikeService;
import com.blog.cms.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private CsvDataService csvDataService;

    @Override
    public Result<Boolean> likeArticle(Long articleId, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        if (csvDataService.findArticleById(articleId) == null) {
            return Result.error("文章不存在");
        }

        if (csvDataService.existsLike(currentUser.getId(), articleId)) {
            return Result.error("已经点赞过了");
        }

        Like like = new Like(currentUser.getId(), articleId);
        int result = csvDataService.insertLike(like);

        if (result > 0) {
            csvDataService.incrementArticleLikeCount(articleId);
            return Result.success(true);
        }
        return Result.error("点赞失败");
    }

    @Override
    public Result<Boolean> unlikeArticle(Long articleId, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        if (!csvDataService.existsLike(currentUser.getId(), articleId)) {
            return Result.error("还没有点赞");
        }

        int result = csvDataService.deleteLikeByUserIdAndArticleId(currentUser.getId(), articleId);

        if (result > 0) {
            csvDataService.decrementArticleLikeCount(articleId);
            return Result.success(false);
        }
        return Result.error("取消点赞失败");
    }

    @Override
    public Result<Boolean> isLiked(Long articleId, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.success(false);
        }
        return Result.success(csvDataService.existsLike(currentUser.getId(), articleId));
    }
}
