package storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Reusable thread-safe JSON storage layer with atomic file persistence.
 */
public class JsonStorage<T> {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final Path filePath;
    private final TypeReference<List<T>> typeReference;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock(true);

    @FunctionalInterface
    public interface StorageOperation<T, R> {
        R execute(List<T> items) throws Exception;
    }

    public JsonStorage(Path filePath, TypeReference<List<T>> typeReference) {
        this.filePath = filePath.toAbsolutePath().normalize();
        this.typeReference = typeReference;
        initializeFileIfNeeded();
    }

    private void initializeFileIfNeeded() {
        rwLock.writeLock().lock();
        try {
            Path parent = filePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                atomicWriteRaw("[]\n");
            } else {
                String content = Files.readString(filePath).trim();
                if (content.isEmpty()) {
                    atomicWriteRaw("[]\n");
                }
            }
        } catch (IOException e) {
            throw new StorageException("Failed to initialize storage file: " + filePath, e);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    private List<T> loadInternal() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try {
            String content = Files.readString(filePath).trim();
            if (content.isEmpty() || content.equals("[]")) {
                return new ArrayList<>();
            }
            try {
                List<T> items = MAPPER.readValue(content, typeReference);
                return items != null ? new ArrayList<>(items) : new ArrayList<>();
            } catch (Exception e) {
                throw new StorageException("Invalid or corrupted JSON in file: " + filePath, e);
            }
        } catch (IOException e) {
            throw new StorageException("Failed to read storage file: " + filePath, e);
        }
    }

    private void saveInternal(List<T> items) {
        try {
            String json = MAPPER.writeValueAsString(items != null ? items : Collections.emptyList());
            atomicWriteRaw(json + "\n");
        } catch (StorageException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageException("Failed to serialize data for file: " + filePath, e);
        }
    }

    private void atomicWriteRaw(String content) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Path tempFile = Files.createTempFile(parent, filePath.getFileName().toString(), ".tmp");
        try {
            Files.writeString(tempFile, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            try {
                Files.move(tempFile, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    public List<T> loadAll() {
        rwLock.readLock().lock();
        try {
            return loadInternal();
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void saveAll(List<T> items) {
        rwLock.writeLock().lock();
        try {
            saveInternal(items);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public <R> R executeRead(StorageOperation<T, R> operation) {
        rwLock.readLock().lock();
        try {
            List<T> items = loadInternal();
            return operation.execute(items);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageException("Failed during read storage operation on " + filePath, e);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public <R> R executeWrite(StorageOperation<T, R> operation) {
        rwLock.writeLock().lock();
        try {
            List<T> items = loadInternal();
            R result = operation.execute(items);
            saveInternal(items);
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageException("Failed during write storage operation on " + filePath, e);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public Path getFilePath() {
        return filePath;
    }

    public static ObjectMapper getMapper() {
        return MAPPER;
    }
}
