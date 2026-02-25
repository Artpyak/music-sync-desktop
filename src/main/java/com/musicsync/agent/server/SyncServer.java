package com.musicsync.agent.server;

import com.musicsync.agent.model.FileInfo;
import com.musicsync.agent.service.MusicService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import io.javalin.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SyncServer {
    private static final Logger log = LoggerFactory.getLogger(SyncServer.class);
    private final Javalin app;
    private final MusicService musicService;
    private final Gson gson;

    public SyncServer(MusicService musicService) {
        this.musicService = musicService;
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        // Настраиваем Javalin с нашим Gson
        this.app = Javalin.create(config -> {
            config.jsonMapper(new JsonMapper() {
                @Override
                public String toJsonString(Object obj, Type type) {
                    return gson.toJson(obj, type);
                }

                @Override
                public <T> T fromJsonString(String json, Type targetType) {
                    return gson.fromJson(json, targetType);
                }

                @Override
                public <T> T fromJsonStream(InputStream inputStream, Type targetType) {
                    return gson.fromJson(new java.io.InputStreamReader(inputStream), targetType);
                }

                public void toJsonStream(Object obj, Type type, OutputStream outputStream) throws IOException {
                    outputStream.write(gson.toJson(obj, type).getBytes(StandardCharsets.UTF_8));
                }
            });
        });

        setupRoutes();
    }

    private void setupRoutes() {
        // Проверка связи
        app.get("/ping", ctx -> ctx.result("Pong! Server is alive."));

        // Список файлов (JSON)
        app.get("/api/files", ctx -> {
            List<FileInfo> files = musicService.scanFiles();
            ctx.json(files);
        });

        // Скачивание файла
        app.get("/api/download/{path}", ctx -> {
            String encodedPath = ctx.pathParam("path");
            String decodedPath = java.net.URLDecoder.decode(encodedPath, StandardCharsets.UTF_8);

            Path fullPath = musicService.getMusicFolder().resolve(decodedPath);

            // Проверка безопасности
            if (!fullPath.normalize().startsWith(musicService.getMusicFolder().normalize())) {
                ctx.status(403).result("Access denied");
                return;
            }

            if (!Files.exists(fullPath)) {
                ctx.status(404).result("File not found");
                return;
            }

            ctx.header("Content-Disposition", "attachment; filename=\"" + fullPath.getFileName() + "\"");
            ctx.header("Content-Type", "application/octet-stream");

            try {
                Files.copy(fullPath, ctx.outputStream());
                log.info("File downloaded: {}", decodedPath);
            } catch (IOException e) {
                log.error("Error sending file", e);
                ctx.status(500).result("Error reading file");
            }
        });
    }

    public void start(String host, int port) {
        app.start(host, port);
        log.info("Server started on http://{}:{}", host, port);
    }

    // Для удобства оставим старый метод
    public void start(int port) {
        start("0.0.0.0", port);
    }

    public void stop() {
        app.stop();
    }
}
