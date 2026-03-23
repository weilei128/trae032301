package com.blog.cms.service;

import com.blog.cms.entity.Article;
import com.blog.cms.entity.Like;
import com.blog.cms.entity.User;
import com.blog.cms.util.CsvUtil;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CsvDataService {

    @Autowired
    private CsvUtil csvUtil;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ========== User Operations ==========

    public User findUserById(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("user");
            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) == id) {
                    return parseUser(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findUserByUsername(String username) {
        try {
            List<CSVRecord> records = csvUtil.readAll("user");
            for (CSVRecord record : records) {
                if (record.get(1).equals(username)) {
                    return parseUser(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<User> findAllUsers() {
        try {
            List<CSVRecord> records = csvUtil.readAll("user");
            return records.stream().map(this::parseUser).collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public int insertUser(User user) {
        try {
            user.setId(csvUtil.getNextId("user"));
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            csvUtil.append("user", userToArray(user));
            return 1;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int updateUser(User user) {
        try {
            List<CSVRecord> records = csvUtil.readAll("user");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) == user.getId()) {
                    user.setCreateTime(parseDateTime(record.get(4)));
                    user.setUpdateTime(LocalDateTime.now());
                    updatedRecords.add(userToArray(user));
                    found = true;
                } else {
                    updatedRecords.add(recordToArray(record));
                }
            }

            if (found) {
                csvUtil.writeAll("user", updatedRecords);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteUser(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("user");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) != id) {
                    updatedRecords.add(recordToArray(record));
                } else {
                    found = true;
                }
            }

            if (found) {
                csvUtil.writeAll("user", updatedRecords);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ========== Article Operations ==========

    public Article findArticleById(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) == id) {
                    return parseArticle(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Article> findAllArticles() {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            return records.stream()
                    .sorted((r1, r2) -> parseDateTime(r2.get(7)).compareTo(parseDateTime(r1.get(7))))
                    .map(this::parseArticle)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Article> findArticlesByTitleLike(String title) {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            return records.stream()
                    .filter(r -> r.get(1).toLowerCase().contains(title.toLowerCase()))
                    .sorted((r1, r2) -> parseDateTime(r2.get(7)).compareTo(parseDateTime(r1.get(7))))
                    .map(this::parseArticle)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Article> findArticlesByAuthorId(Long authorId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            return records.stream()
                    .filter(r -> Long.parseLong(r.get(3)) == authorId)
                    .sorted((r1, r2) -> parseDateTime(r2.get(7)).compareTo(parseDateTime(r1.get(7))))
                    .map(this::parseArticle)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public int insertArticle(Article article) {
        try {
            article.setId(csvUtil.getNextId("article"));
            article.setViewCount(0);
            article.setLikeCount(0);
            article.setCreateTime(LocalDateTime.now());
            article.setUpdateTime(LocalDateTime.now());
            csvUtil.append("article", articleToArray(article));
            return 1;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int updateArticle(Article article) {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) == article.getId()) {
                    Article existing = parseArticle(record);
                    article.setAuthorId(existing.getAuthorId());
                    article.setAuthorName(existing.getAuthorName());
                    // 如果传入的viewCount为null或0，保留原有值
                    if (article.getViewCount() == null || article.getViewCount() == 0) {
                        article.setViewCount(existing.getViewCount());
                    }
                    // 如果传入的likeCount为null或0，保留原有值
                    if (article.getLikeCount() == null || article.getLikeCount() == 0) {
                        article.setLikeCount(existing.getLikeCount());
                    }
                    article.setCreateTime(existing.getCreateTime());
                    article.setUpdateTime(LocalDateTime.now());
                    updatedRecords.add(articleToArray(article));
                    found = true;
                } else {
                    updatedRecords.add(recordToArray(record));
                }
            }

            if (found) {
                csvUtil.writeAll("article", updatedRecords);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteArticle(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("article");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) != id) {
                    updatedRecords.add(recordToArray(record));
                } else {
                    found = true;
                }
            }

            if (found) {
                csvUtil.writeAll("article", updatedRecords);
                // Also delete related likes
                deleteLikesByArticleId(id);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int incrementArticleViewCount(Long id) {
        Article article = findArticleById(id);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            return updateArticle(article);
        }
        return 0;
    }

    public int incrementArticleLikeCount(Long id) {
        Article article = findArticleById(id);
        if (article != null) {
            article.setLikeCount(article.getLikeCount() + 1);
            return updateArticle(article);
        }
        return 0;
    }

    public int decrementArticleLikeCount(Long id) {
        Article article = findArticleById(id);
        if (article != null && article.getLikeCount() > 0) {
            article.setLikeCount(article.getLikeCount() - 1);
            return updateArticle(article);
        }
        return 0;
    }

    // ========== Like Operations ==========

    public Like findLikeById(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) == id) {
                    return parseLike(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Like findLikeByUserIdAndArticleId(Long userId, Long articleId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(1)) == userId && Long.parseLong(record.get(2)) == articleId) {
                    return parseLike(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Like> findLikesByArticleId(Long articleId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            return records.stream()
                    .filter(r -> Long.parseLong(r.get(2)) == articleId)
                    .map(this::parseLike)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Like> findLikesByUserId(Long userId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            return records.stream()
                    .filter(r -> Long.parseLong(r.get(1)) == userId)
                    .map(this::parseLike)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public int insertLike(Like like) {
        try {
            like.setId(csvUtil.getNextId("like"));
            like.setCreateTime(LocalDateTime.now());
            csvUtil.append("like", likeToArray(like));
            return 1;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteLike(Long id) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (Long.parseLong(record.get(0)) != id) {
                    updatedRecords.add(recordToArray(record));
                } else {
                    found = true;
                }
            }

            if (found) {
                csvUtil.writeAll("like", updatedRecords);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteLikeByUserIdAndArticleId(Long userId, Long articleId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            List<String[]> updatedRecords = new ArrayList<>();
            boolean found = false;

            for (CSVRecord record : records) {
                if (!(Long.parseLong(record.get(1)) == userId && Long.parseLong(record.get(2)) == articleId)) {
                    updatedRecords.add(recordToArray(record));
                } else {
                    found = true;
                }
            }

            if (found) {
                csvUtil.writeAll("like", updatedRecords);
                return 1;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean existsLike(Long userId, Long articleId) {
        return findLikeByUserIdAndArticleId(userId, articleId) != null;
    }

    private void deleteLikesByArticleId(Long articleId) {
        try {
            List<CSVRecord> records = csvUtil.readAll("like");
            List<String[]> updatedRecords = records.stream()
                    .filter(r -> Long.parseLong(r.get(2)) != articleId)
                    .map(this::recordToArray)
                    .collect(Collectors.toList());
            csvUtil.writeAll("like", updatedRecords);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ========== Helper Methods ==========

    private User parseUser(CSVRecord record) {
        User user = new User();
        user.setId(Long.parseLong(record.get(0)));
        user.setUsername(record.get(1));
        user.setPassword(record.get(2));
        user.setNickname(record.get(3));
        user.setCreateTime(parseDateTime(record.get(4)));
        user.setUpdateTime(parseDateTime(record.get(5)));
        return user;
    }

    private String[] userToArray(User user) {
        return new String[]{
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getPassword(),
                user.getNickname(),
                formatDateTime(user.getCreateTime()),
                formatDateTime(user.getUpdateTime())
        };
    }

    private Article parseArticle(CSVRecord record) {
        Article article = new Article();
        article.setId(Long.parseLong(record.get(0)));
        article.setTitle(record.get(1));
        article.setContent(record.get(2));
        article.setAuthorId(Long.parseLong(record.get(3)));
        article.setAuthorName(record.get(4));
        article.setViewCount(Integer.parseInt(record.get(5)));
        article.setLikeCount(Integer.parseInt(record.get(6)));
        article.setCreateTime(parseDateTime(record.get(7)));
        article.setUpdateTime(parseDateTime(record.get(8)));
        return article;
    }

    private String[] articleToArray(Article article) {
        return new String[]{
                String.valueOf(article.getId()),
                article.getTitle(),
                article.getContent(),
                String.valueOf(article.getAuthorId()),
                article.getAuthorName(),
                String.valueOf(article.getViewCount()),
                String.valueOf(article.getLikeCount()),
                formatDateTime(article.getCreateTime()),
                formatDateTime(article.getUpdateTime())
        };
    }

    private Like parseLike(CSVRecord record) {
        Like like = new Like();
        like.setId(Long.parseLong(record.get(0)));
        like.setUserId(Long.parseLong(record.get(1)));
        like.setArticleId(Long.parseLong(record.get(2)));
        like.setCreateTime(parseDateTime(record.get(3)));
        return like;
    }

    private String[] likeToArray(Like like) {
        return new String[]{
                String.valueOf(like.getId()),
                String.valueOf(like.getUserId()),
                String.valueOf(like.getArticleId()),
                formatDateTime(like.getCreateTime())
        };
    }

    private String[] recordToArray(CSVRecord record) {
        String[] array = new String[record.size()];
        for (int i = 0; i < record.size(); i++) {
            array[i] = record.get(i);
        }
        return array;
    }

    private LocalDateTime parseDateTime(String str) {
        if (str == null || str.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(str, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return LocalDateTime.now().format(DATE_TIME_FORMATTER);
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }
}
