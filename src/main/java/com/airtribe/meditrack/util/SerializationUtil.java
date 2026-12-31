package com.airtribe.meditrack.util;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SerializationUtil {
    private SerializationUtil() {
    }

    public static void write(Path path, Object value) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(path))) {
            output.writeObject(value);
        }
    }

    public static <T> T read(Path path, Class<T> expectedType) throws IOException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(path))) {
            input.setObjectInputFilter(SerializationUtil::allowMediTrackTypes);
            Object value = input.readObject();
            if (!expectedType.isInstance(value)) {
                throw new IOException("Serialized value is not a " + expectedType.getSimpleName() + ".");
            }
            return expectedType.cast(value);
        } catch (ClassNotFoundException exception) {
            throw new IOException("Serialized class is unavailable.", exception);
        }
    }

    private static ObjectInputFilter.Status allowMediTrackTypes(ObjectInputFilter.FilterInfo info) {
        Class<?> type = info.serialClass();
        if (type == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        if (info.depth() > 20 || info.references() > 10_000
                || info.streamBytes() > 10_000_000 || info.arrayLength() > 100_000) {
            return ObjectInputFilter.Status.REJECTED;
        }
        String packageName = type.getPackageName();
        if (type.isPrimitive()
                || packageName.equals("com.airtribe.meditrack.entity")
                || type == String.class
                || type == Enum.class
                || packageName.equals("java.time")) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }
}
