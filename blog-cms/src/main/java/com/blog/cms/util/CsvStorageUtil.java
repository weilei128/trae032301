package com.blog.cms.util;

import com.opencsv.CSVWriter;
import com.opencsv.bean.*;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

@Component
public class CsvStorageUtil {

    private static final String DATA_DIR = "./data";

    private void ensureDirExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public <T> List<T> readAll(String fileName, Class<T> clazz) {
        ensureDirExists();
        File file = new File(DATA_DIR, fileName);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withType(clazz)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .build();
            return csvToBean.parse();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public <T> void writeAll(String fileName, List<T> data) {
        ensureDirExists();
        File file = new File(DATA_DIR, fileName);
        
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            StatefulBeanToCsv<T> beanToCsv = new StatefulBeanToCsvBuilder<T>(writer)
                    .withSeparator(',')
                    .withQuotechar(CSVWriter.DEFAULT_QUOTE_CHARACTER)
                    .withEscapechar(CSVWriter.DEFAULT_ESCAPE_CHARACTER)
                    .withLineEnd(CSVWriter.DEFAULT_LINE_END)
                    .build();
            beanToCsv.write(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public <T> T findById(String fileName, Class<T> clazz, Long id) {
        List<T> list = readAll(fileName, clazz);
        try {
            for (T item : list) {
                Long itemId = (Long) item.getClass().getMethod("getId").invoke(item);
                if (id.equals(itemId)) {
                    return item;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public <T> List<T> findBy(String fileName, Class<T> clazz, Predicate<T> predicate) {
        List<T> list = readAll(fileName, clazz);
        List<T> result = new ArrayList<>();
        for (T item : list) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public <T> T findOneBy(String fileName, Class<T> clazz, Predicate<T> predicate) {
        List<T> list = readAll(fileName, clazz);
        for (T item : list) {
            if (predicate.test(item)) {
                return item;
            }
        }
        return null;
    }

    public <T> void save(String fileName, T entity) {
        List<T> list = readAll(fileName, (Class<T>) entity.getClass());
        list.add(entity);
        writeAll(fileName, list);
    }

    public <T> void update(String fileName, T entity, Long id) {
        List<T> list = readAll(fileName, (Class<T>) entity.getClass());
        for (int i = 0; i < list.size(); i++) {
            try {
                Long itemId = (Long) list.get(i).getClass().getMethod("getId").invoke(list.get(i));
                if (id.equals(itemId)) {
                    list.set(i, entity);
                    break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        writeAll(fileName, list);
    }

    public <T> void delete(String fileName, Class<T> clazz, Long id) {
        List<T> list = readAll(fileName, clazz);
        list.removeIf(item -> {
            try {
                Long itemId = (Long) item.getClass().getMethod("getId").invoke(item);
                return id.equals(itemId);
            } catch (Exception e) {
                return false;
            }
        });
        writeAll(fileName, list);
    }

    public Long getNextId(String fileName, Class<?> clazz) {
        List<?> list = readAll(fileName, clazz);
        AtomicLong maxId = new AtomicLong(0);
        for (Object item : list) {
            try {
                Long id = (Long) item.getClass().getMethod("getId").invoke(item);
                if (id > maxId.get()) {
                    maxId.set(id);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return maxId.get() + 1;
    }

    public long count(String fileName, Class<?> clazz) {
        return readAll(fileName, clazz).size();
    }

    public <T> List<T> findAll(String fileName, Class<T> clazz) {
        return readAll(fileName, clazz);
    }
}
