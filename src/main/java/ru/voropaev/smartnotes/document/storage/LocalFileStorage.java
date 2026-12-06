package ru.voropaev.smartnotes.document.storage;

import org.springframework.stereotype.Component;
import ru.voropaev.smartnotes.document.storage.exception.StorageException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class LocalFileStorage implements FileStorage {

    private final Path absolutePath;

    public LocalFileStorage(StorageProperties properties) {
        absolutePath = properties.root().toAbsolutePath().normalize();
        try {
            Files.createDirectories(absolutePath);
        } catch (IOException exception) {
            throw new StorageException(exception.getMessage(), exception);
        }
    }

    @Override
    public StoredFile store(InputStream content) {
        String key = UUID.randomUUID().toString();
        MessageDigest digest = newSha256();

        Path tmp;
        try {
            tmp = Files.createTempFile(absolutePath, "upload-", ".tmp");
        } catch (IOException exception) {
            throw new StorageException("Failed to create tmp file in " + absolutePath, exception);
        }

        boolean moved = false;
        try (InputStream in = new DigestInputStream(content, digest)) {
            long size = Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);

            Files.move(tmp, absolutePath.resolve(key), StandardCopyOption.ATOMIC_MOVE);
            moved = true;

            String sha256 = HexFormat.of().formatHex(digest.digest());
            return new StoredFile(key, size, sha256);
        } catch (IOException e) {
            throw new StorageException("Failed to store file", e);
        } finally {
            if (!moved) {
                deleteQuietly(tmp);
            }
        }

    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }


    private static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    @Override
    public InputStream open(String storageKey) {
        Path path = resolve(storageKey);
        try {
            return Files.newInputStream(path);
        } catch (NoSuchFileException e) {
            throw new StorageException("File not found in storage: " + storageKey, e);
        } catch (IOException e) {
            throw new StorageException("Failed to open file: " + storageKey, e);
        }
    }

    @Override
    public void delete(String storageKey) {
        Path path = resolve(storageKey);
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new StorageException("Failed to delete file: " + storageKey, e);
        }
    }


    private Path resolve(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            throw new StorageException("Storage key is empty");
        }

        Path path = absolutePath.resolve(storageKey).normalize();
        if (!path.startsWith(absolutePath) || path.equals(absolutePath)) {
            throw new StorageException("Invalid storage key: " + storageKey);
        }
        return path;
    }

}
