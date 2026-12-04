package com.vehiclerental.persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * File-based {@link DataRepository} using Java object serialization.
 */
public class FileDataRepository implements DataRepository {
    private final Path storagePath;

    public FileDataRepository(Path storagePath) {
        this.storagePath = storagePath;
    }

    @Override
    public void save(RentalSnapshot snapshot) throws IOException {
        Path parent = storagePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(storagePath)))) {
            oos.writeObject(snapshot);
        }
    }

    @Override
    public RentalSnapshot load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(storagePath)))) {
            return (RentalSnapshot) ois.readObject();
        }
    }

    @Override
    public boolean exists() {
        try {
            return Files.exists(storagePath) && Files.size(storagePath) > 0;
        } catch (IOException e) {
            return false;
        }
    }

    public Path getStoragePath() {
        return storagePath;
    }
}
