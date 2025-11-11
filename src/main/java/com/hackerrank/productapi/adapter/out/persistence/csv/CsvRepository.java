package com.hackerrank.productapi.adapter.out.persistence.csv;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import static com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceExceptionCode.*;

/**
 * Generic abstract CSV repository that provides read and write operations for entity persistence.
 * <p>
 * Implements thread-safety using a {@link ReentrantReadWriteLock} for concurrent access control.
 * Designed for small datasets where CSV-based persistence is acceptable (e.g., coding challenges, demos).
 *
 * @param <T> Type of entity to persist
 */
@Slf4j
public abstract class CsvRepository<T> {

    private final Class<T> type;
    private final Path filePath;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    public static final String SEPARATOR = ",";

    public CsvRepository(Class<T> type, String filePath) {
        this.type = type;
        this.filePath = Paths.get(filePath);
        ensureFileWithHeader();
    }

    /**
     * List entity from offset to offset + limit
     *
     * @param offset Number of entities to skip
     * @param limit  Maximum number of entities to return
     * @return List of entities
     */
    public List<T> findAll(int offset, int limit) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return List.of();

            String[] headers = header.split(SEPARATOR);

            List<T> results = reader.lines()
                    .skip(offset)
                    .limit(limit)
                    .map(line -> deserialize(line, headers))
                    .toList();

            log.debug("Read {} entities from CSV (offset={}, limit={})", results.size(), offset, limit);
            return results;

        } catch (IOException e) {
            log.error("Failed to read CSV file '{}'", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Finds an entity by its ID.
     *
     * @param id Entity ID
     * @return Optional containing the entity if found, or empty otherwise
     */
    public Optional<T> findById(String id) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return Optional.empty();

            String[] headers = header.split(SEPARATOR);

            Optional<T> result = reader.lines()
                    .filter(line -> line.startsWith(id + SEPARATOR))
                    .findFirst()
                    .map(line -> deserialize(line, headers));

            log.debug("Lookup by ID {} -> {}", id, result.isPresent() ? "found" : "not found");
            return result;

        } catch (IOException e) {
            log.error("Error reading CSV file '{}'", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Finds all entities matching a given set of IDs.
     *
     * @param ids Set of entity IDs
     * @return List of matching entities
     */
    public List<T> findByIds(Set<String> ids) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return List.of();

            String[] headers = header.split(SEPARATOR);

            List<T> results = reader.lines()
                    .filter(line -> ids.contains(line.split(SEPARATOR, 2)[0]))
                    .map(line -> deserialize(line, headers))
                    .toList();

            log.debug("Found {} entities for IDs {}", results.size(), ids);
            return results;

        } catch (IOException e) {
            log.error("Failed to read CSV file '{}'", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Persists a new entity by appending it to the CSV file.
     *
     * @param entity Entity to persist
     * @return Persisted entity
     */
    public T persist(T entity) {
        lock.writeLock().lock();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            String line = serialize(entity);
            writer.write(line);
            writer.newLine();
            log.info("Persisted new entity: {}", entity);
            return entity;

        } catch (IOException e) {
            log.error("Failed to persist entity {} to CSV '{}'", entity, filePath, e);
            throw new PersistenceException(ERROR_WRITING_CSV);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Counts the total number of records in the CSV file.
     *
     * @return Record count (excluding header)
     */
    public long countRecords() {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            long count = reader.lines().skip(1).count();
            log.debug("Counted {} records in {}", count, filePath);
            return count;

        } catch (IOException e) {
            log.error("Failed to count records in '{}'", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Updates an existing entity in the CSV file.
     *
     * @param id            Entity ID
     * @param updatedEntity Updated entity data
     * @return True if the entity was found and updated, false otherwise
     */
    public boolean update(String id, T updatedEntity) {
        lock.writeLock().lock();
        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");

        try (BufferedReader reader = Files.newBufferedReader(filePath);
             BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            String header = reader.readLine();
            if (header == null) return false;

            writer.write(header);
            writer.newLine();

            String newLine = serialize(updatedEntity);
            boolean updated = false;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(id + SEPARATOR)) {
                    writer.write(newLine);
                    updated = true;
                    log.debug("Updated entity with ID {} in CSV", id);
                } else {
                    writer.write(line);
                }
                writer.newLine();
            }

            writer.flush();
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
            if (updated) log.info("Entity with ID {} successfully updated in {}", id, filePath);
            return updated;

        } catch (IOException e) {
            log.error("Failed to update entity with ID {} in '{}'", id, filePath, e);
            throw new PersistenceException(ERROR_UPDATING_CSV);
        } finally {
            tryDeleteFile(tempFile);
            lock.writeLock().unlock();
        }
    }

    /**
     * Deletes an entity by its ID.
     *
     * @param id Entity ID
     * @return True if deleted successfully, false otherwise
     */
    public boolean deleteById(String id) {
        lock.writeLock().lock();
        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");

        try (BufferedReader reader = Files.newBufferedReader(filePath);
             BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            String header = reader.readLine();
            if (header == null) return false;

            writer.write(header);
            writer.newLine();

            boolean deleted = false;
            String line;
            while ((line = reader.readLine()) != null) {
                if (!deleted && line.startsWith(id + SEPARATOR)) {
                    deleted = true;
                    log.debug("Deleting entity with ID {}", id);
                    continue;
                }
                writer.write(line);
                writer.newLine();
            }

            writer.flush();
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);

            if (deleted)
                log.info("Entity with ID {} deleted from {}", id, filePath);
            else
                log.warn("Entity with ID {} not found for deletion", id);

            return deleted;

        } catch (IOException e) {
            log.error("Error deleting entity with ID {} from '{}'", id, filePath, e);
            throw new PersistenceException(ERROR_UPDATING_CSV);
        } finally {
            tryDeleteFile(tempFile);
            lock.writeLock().unlock();
        }
    }

    /**
     * Clean the file database
     */
    public void clean() {
        lock.writeLock().lock();
        try {
            tryDeleteFile(filePath);
            ensureFileWithHeader();
            log.info("CSV file deleted: {}", filePath);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Ensures that the CSV file exists and contains a valid header.
     * If not, creates it based on the entity's field names.
     */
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
                    .collect(Collectors.joining(SEPARATOR));

            Files.write(filePath, Collections.singletonList(header));
            log.info("CSV file created with header: {}", header);

        } catch (IOException e) {
            log.error("Failed to create CSV file: {}", filePath, e);
            throw new PersistenceException(ERROR_CREATING_CSV);
        }
    }

    private void tryDeleteFile(Path tempFile) {
        try {
            if (Files.exists(tempFile)) {
                Files.delete(tempFile);
            }
        } catch (IOException e) {
            log.warn("Failed to delete temporary file: {}", tempFile);
        }
    }

    /** Converts a CSV line to an entity instance. */
    public abstract T deserialize(String line, String[] headers);

    /** Converts an entity instance into a CSV line. */
    public abstract String serialize(T entity);
}
