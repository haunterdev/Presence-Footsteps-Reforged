package com.xy.presence_footsteps_reforged.util;

import com.google.gson.stream.JsonWriter;
import java.io.IOException;

public class JsonObjectWriter implements AutoCloseable {
    private final JsonWriter writer;

    private JsonObjectWriter(JsonWriter writer) {
        this.writer = writer;
    }

    public static JsonObjectWriter of(JsonWriter writer) throws IOException {
        writer.setIndent("    ");
        return new JsonObjectWriter(writer);
    }

    public JsonWriter writer() {
        return this.writer;
    }

    public void field(String name, String data) throws IOException {
        this.writer.name(name);
        this.writer.value(data);
    }

    public void object(WriteAction action) throws IOException {
        this.writer.beginObject();
        action.write();
        this.writer.endObject();
    }

    public void object(String name, WriteAction action) throws IOException {
        this.writer.name(name);
        this.object(action);
    }

    public void array(String name, WriteAction action) throws IOException {
        this.writer.name(name);
        this.writer.beginArray();
        action.write();
        this.writer.endArray();
    }

    public <T> void each(Iterable<T> iterable, WriteConsumer<T> action) throws IOException {
        for (T t : iterable) {
            action.write(t);
        }
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    @FunctionalInterface
    public interface WriteAction {
        void write() throws IOException;
    }

    @FunctionalInterface
    public interface WriteConsumer<T> {
        void write(T t) throws IOException;
    }
}
