package com.rideease.repository;

import com.rideease.exception.StorageException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.function.UnaryOperator;
import java.util.zip.CRC32;

/** A small desktop dataset. Readers see either the old file or the complete new one. */
abstract class LocalFile<T> {
    static final Path DEFAULT_DIRECTORY = Path.of(System.getProperty("user.home"), ".rideease");
    private final Path file;
    private final String header;

    LocalFile(Path directory, String name) {
        this(directory, name, 1);
    }

    LocalFile(Path directory, String name, int version) {
        file = directory.resolve(name + ".dat").toAbsolutePath();
        header = "RideEase/" + name + "/" + version;
    }

    abstract T initialData();
    abstract T decode(DataInputStream input) throws IOException;
    abstract void encode(DataOutputStream output, T data) throws IOException;

    T decodeLegacy(String previousHeader, DataInputStream input) throws IOException {
        throw new IOException("Unexpected file type or version");
    }

    final T read() {
        if (Files.notExists(file)) {
            return initialData();
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            int size = bytes.length - Integer.BYTES;
            if (size < 0 || checksum(bytes, size) != ByteBuffer.wrap(bytes, size, Integer.BYTES).getInt()) {
                throw new IOException("Missing or invalid checksum");
            }
            try (var input = new DataInputStream(new ByteArrayInputStream(bytes, 0, size))) {
                String storedHeader = input.readUTF();
                T data = header.equals(storedHeader) ? decode(input) : decodeLegacy(storedHeader, input);
                if (input.read() != -1) {
                    throw new IOException("Unexpected trailing data");
                }
                return data;
            }
        } catch (IOException | RuntimeException ex) {
            throw new StorageException("Cannot read " + file.getFileName() + ". Check the file or restore a backup.", ex);
        }
    }

    // Keep the lock on a separate file because the data file is replaced during a save.
    final void change(UnaryOperator<T> edit) {
        Path lockPath = file.resolveSibling(file.getFileName() + ".lock");
        try {
            Files.createDirectories(file.getParent());
            try (var channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var lock = channel.tryLock()) {
                if (lock == null) {
                    throw new IOException("File is busy");
                }
                T updated = edit.apply(read());
                var bytes = new ByteArrayOutputStream();
                try (var output = new DataOutputStream(bytes)) {
                    output.writeUTF(header);
                    encode(output, updated);
                }
                replace(bytes.toByteArray());
            }
        } catch (IOException | OverlappingFileLockException ex) {
            throw new StorageException("Cannot save " + file.getFileName() + ". Check folder access and retry.", ex);
        }
    }

    private void replace(byte[] payload) throws IOException {
        Path staging = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        try {
            try (var output = new DataOutputStream(Files.newOutputStream(staging))) {
                output.write(payload);
                output.writeInt(checksum(payload, payload.length));
            }
            try (var channel = FileChannel.open(staging, StandardOpenOption.WRITE)) {
                channel.force(true);
            }
            Files.move(staging, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            try {
                Files.deleteIfExists(staging);
            } catch (IOException cleanup) {
                ex.addSuppressed(cleanup);
            }
            throw ex;
        }
    }

    private static int checksum(byte[] data, int size) {
        var crc = new CRC32();
        crc.update(data, 0, size);
        return (int) crc.getValue();
    }
}
