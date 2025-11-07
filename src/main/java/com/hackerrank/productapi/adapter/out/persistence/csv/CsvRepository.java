package com.hackerrank.productapi.adapter.out.persistence.csv;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import static com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceExceptionCode.*;

public abstract class CsvRepository<T> {

    private final Class<T> type;
    private final Path filePath;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public CsvRepository(Class<T> type, String filePath) {
        this.type = type;
        this.filePath = Paths.get(filePath);
        ensureFileWithHeader();
    }

    public Page<T> findAll(Pageable pageable) {
        lock.readLock().lock();
        int offset = (int) pageable.getOffset();
        int limit = pageable.getPageSize();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return Page.empty(pageable);

            String[] headers = header.split(",");

            List<T> result =  reader.lines()
                    .skip(offset)
                    .limit(limit)
                    .map(line -> deserialize(line, headers))
                    .toList();
            int total = result.size();

            return new PageImpl<>(result, pageable, total);

        } catch (IOException e) {
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    public T persist(T entity) {
        lock.writeLock().lock();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            String line = serialize(entity);
            writer.write(line);
            writer.newLine();
            return entity;
        } catch (IOException e) {
            throw new RuntimeException(ERROR_WRITING_CSV, e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void ensureFileWithHeader() {
        if (Files.exists(filePath)) return;

        try {
            Files.createDirectories(filePath.getParent());
            Files.createFile(filePath);

            Field[] fields = Arrays.stream(type.getDeclaredFields())
                    .filter(f -> !f.isAnnotationPresent(JsonIgnore.class))
                    .toArray(Field[]::new);

            String header = Arrays.stream(fields)
                    .map(Field::getName)
                    .collect(Collectors.joining(","));

            Files.write(filePath, Collections.singletonList(header));
        } catch (IOException e) {
            throw new RuntimeException(ERROR_CREATING_CSV, e);
        }
    }

    /**
     * Method to deserialize csv line to object.
     *
     * @param line csv line
     * @param headers csv headers
     * @return deserialized object
     */
    public abstract T deserialize(String line, String[] headers);

    /**
     * Method to serialize object to CSV line.
     *
     * @param entity entity to be serialized
     * @return serialized object
     */
    public abstract String serialize(T entity);


}

