package com.blog.cms.util;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvUtil {

    @Value("${csv.data.path}")
    private String dataPath;

    @Value("${csv.data.user-file}")
    private String userFileName;

    @Value("${csv.data.article-file}")
    private String articleFileName;

    @Value("${csv.data.like-file}")
    private String likeFileName;

    private Path userFilePath;
    private Path articleFilePath;
    private Path likeFilePath;

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(dataPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            userFilePath = path.resolve(userFileName);
            articleFilePath = path.resolve(articleFileName);
            likeFilePath = path.resolve(likeFileName);

            // Initialize files with headers if they don't exist
            initFile(userFilePath, "id,username,password,nickname,createTime,updateTime");
            initFile(articleFilePath, "id,title,content,authorId,authorName,viewCount,likeCount,createTime,updateTime");
            initFile(likeFilePath, "id,userId,articleId,createTime");
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize CSV files", e);
        }
    }

    private void initFile(Path filePath, String header) throws IOException {
        if (!Files.exists(filePath)) {
            Files.createFile(filePath);
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8);
                 CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
                printer.printRecord((Object[]) header.split(","));
            }
        }
    }

    public List<CSVRecord> readAll(String type) throws IOException {
        Path filePath = getFilePath(type);
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim())) {
            return new ArrayList<>(parser.getRecords());
        }
    }

    public void writeAll(String type, List<String[]> records) throws IOException {
        Path filePath = getFilePath(type);
        String header = getHeader(type);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            printer.printRecord((Object[]) header.split(","));
            for (String[] record : records) {
                printer.printRecord((Object[]) record);
            }
        }
    }

    public void append(String type, String[] record) throws IOException {
        Path filePath = getFilePath(type);
        boolean fileExists = Files.exists(filePath);

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(filePath.toFile(), true), StandardCharsets.UTF_8));
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            printer.printRecord((Object[]) record);
        }
    }

    private Path getFilePath(String type) {
        switch (type) {
            case "user":
                return userFilePath;
            case "article":
                return articleFilePath;
            case "like":
                return likeFilePath;
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }

    private String getHeader(String type) {
        switch (type) {
            case "user":
                return "id,username,password,nickname,createTime,updateTime";
            case "article":
                return "id,title,content,authorId,authorName,viewCount,likeCount,createTime,updateTime";
            case "like":
                return "id,userId,articleId,createTime";
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }

    public long getNextId(String type) throws IOException {
        List<CSVRecord> records = readAll(type);
        if (records.isEmpty()) {
            return 1;
        }
        long maxId = 0;
        for (CSVRecord record : records) {
            try {
                long id = Long.parseLong(record.get(0));
                if (id > maxId) {
                    maxId = id;
                }
            } catch (NumberFormatException e) {
                // Skip invalid records
            }
        }
        return maxId + 1;
    }
}
