package com.blog.cms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;

@Configuration
public class CsvConfig {

    @Value("${csv.storage.path}")
    private String storagePath;

    @PostConstruct
    public void init() {
        File directory = new File(storagePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    public String getStoragePath() {
        return storagePath;
    }
}
