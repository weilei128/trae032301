package com.example.blogcms.util;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CsvUtil {

    private static final String CSV_DIR = "data/";

    static {
        File dir = new File(CSV_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static <T> List<T> readCsv(Class<T> clazz, String fileName) {
        String filePath = CSV_DIR + fileName;
        File file = new File(filePath);
        
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = Files.newBufferedReader(Paths.get(filePath))) {
            CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withType(clazz)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();
            List<T> result = csvToBean.parse();
            return new ArrayList<>(result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static <T> void writeCsv(List<T> data, String fileName) {
        String filePath = CSV_DIR + fileName;
        
        try (Writer writer = Files.newBufferedWriter(Paths.get(filePath))) {
            StatefulBeanToCsv<T> beanToCsv = new StatefulBeanToCsvBuilder<T>(writer)
                    .withQuotechar(CSVWriter.NO_QUOTE_CHARACTER)
                    .withSeparator(CSVWriter.DEFAULT_SEPARATOR)
                    .withOrderedResults(false)
                    .build();
            beanToCsv.write(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Long getNextId(List<? extends Object> list) {
        if (list == null || list.isEmpty()) {
            return 1L;
        }
        
        try {
            Long maxId = 0L;
            for (Object obj : list) {
                java.lang.reflect.Method method = obj.getClass().getMethod("getId");
                Long id = (Long) method.invoke(obj);
                if (id > maxId) {
                    maxId = id;
                }
            }
            return maxId + 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 1L;
        }
    }

    public static String getCurrentTime() {
        return java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
