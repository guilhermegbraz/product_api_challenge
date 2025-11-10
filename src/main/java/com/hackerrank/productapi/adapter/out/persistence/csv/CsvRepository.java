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
 * Abstract generic csv repository. Operations are implemented with read/write locks.
 *
 * @param <T> Entity to be stored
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
     * @param offset number of entities to skip
     * @param limit quantity of entity to return
     * @return list of entity
     */
    public List<T> findAll(int offset, int limit) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return List.of();

            String[] headers = header.split(SEPARATOR);

            return reader.lines()
                    .skip(offset)
                    .limit(limit)
                    .map(line -> deserialize(line, headers))
                    .toList();
        } catch (IOException e) {
            log.error("Failed to read CSV: {}", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Find entity by id. Method locks csv file and reads line by line looking for id match.
     *
     * @param id entity id to be found
     * @return Optional of entity
     */
    public Optional<T> findById(String id) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return Optional.empty();
            String[] headers = header.split(SEPARATOR);
            return reader.lines()
                    .filter(line -> line.trim().startsWith(id))
                    .findFirst()
                    .flatMap(line -> Optional.of(deserialize(line, headers)));

        } catch (IOException e) {
            log.error("Failed to read CSV: {}", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Find entity by id. Method locks csv file and reads line by line looking for id match.
     *
     * @param ids entity id to be found
     * @return Optional of entity
     */
    public List<T> findByIds(Set<String> ids) {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();
            if (header == null) return List.of();
            String[] headers = header.split(SEPARATOR);
            return reader.lines()
                    .filter(line -> ids.contains(line.trim().split(SEPARATOR, 2)[0]))
                    .map(line -> deserialize(line, headers))
                    .toList();

        } catch (IOException e) {
            log.error("Failed to read CSV: {}", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Lock CSV file and save new register.
     *
     * @param entity entity to be saved
     * @return persisted entity
     */
    public T persist(T entity) {
        lock.writeLock().lock();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            String line = serialize(entity);
            writer.write(line);
            writer.newLine();
            log.info("Saved entity with {} in {}", entity, filePath);
            return entity;
        } catch (IOException e) {
            log.error("Failed to write entity {} on  CSV: {}", entity, filePath, e);
            throw new RuntimeException(ERROR_WRITING_CSV, e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Counts the number of records in the CSV file.
     *
     * @return number of records
     */
    public long countRecords() {
        lock.readLock().lock();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            return reader.lines().skip(1).count();
        } catch (IOException e) {
            log.error("Failed to read CSV: {}", filePath, e);
            throw new PersistenceException(ERROR_READING_CSV);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Lock the CSV file, read all lines writes to a new file. When the entity to be updated is found,
     * update it and write on the new file.
     * By the end of the process, the temp file replaces the original file.
     *
     * @param id id of the entity to be updated
     * @param updatedEntity entity to be updated
     * @return true if the entity was updated
     */
    public boolean update(String id, T updatedEntity) {
        lock.writeLock().lock();
        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        String newLine = serialize(updatedEntity);
        try (BufferedReader reader = Files.newBufferedReader(filePath);
             BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)
        ) {
            String header = reader.readLine();
            if (header == null) return false;
            writer.write(header);
            writer.newLine();

            boolean updated = false;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(id)) {
                    writer.write(newLine);
                    updated = true;
                } else {
                    writer.write(line);
                }
                writer.newLine();
            }

            writer.flush();
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Updated entity with ID {} in {}", id, filePath);

            return updated;
        } catch (IOException e) {
            log.error("Failed to update entity in CSV: {}", filePath, e);
            throw new PersistenceException(ERROR_UPDATING_CSV);
        } finally {
            tryDeleteTemp(tempFile);
            lock.writeLock().unlock();
        }
    }

    /**
     * Lock the CSV file, read all lines writes to a new file. When the entity to be deleted is found,
     * it skips it and writes all other lines on the new file.
     *
     * @param id entity id to be deleted
     * @return true if the entity was deleted
     */
    public boolean deleteById(String id) {
        lock.writeLock().lock();
        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");

        try (BufferedReader reader = Files.newBufferedReader(filePath);
             BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)
        ) {
            String header = reader.readLine();
            if (header == null) return false;
            writer.write(header);
            writer.newLine();

            boolean deleted = false;
            String line;
            while ((line = reader.readLine()) != null) {
                if (!deleted && line.startsWith(id)) {
                    deleted = true;
                    continue;
                }
                writer.write(line);
                writer.newLine();
            }
            writer.flush();
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Deleted entity with ID {} from {}", id, filePath);

            return deleted;

        } catch (IOException e) {
            log.error("Failed to delete entity with ID {} from CSV: {}", id, filePath, e);
            throw new PersistenceException(ERROR_UPDATING_CSV);
        } finally {
            tryDeleteTemp(tempFile);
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
                    .collect(Collectors.joining(SEPARATOR));

            Files.write(filePath, Collections.singletonList(header));
        } catch (IOException e) {
            throw new RuntimeException(ERROR_CREATING_CSV, e);
        }
    }

    private void tryDeleteTemp(Path tempFile) {
        try {
            if (Files.exists(tempFile)) {
                Files.delete(tempFile);
            }
        } catch (IOException e) {
            log.warn("Failed to delete temporary file: {}", tempFile);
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

