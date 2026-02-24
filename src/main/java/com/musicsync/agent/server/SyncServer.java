package com.musicsync.agent.server;

import com.musicsync.agent.model.FileInfo;
import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SyncServer {
    private static final Logger log = LoggerFactory.getLogger(SyncServer.class);
    private final Javalin app;

    public SyncServer() {
        this.app = Javalin.create();
    }

    public void start(int port) {
        // Эндпоинт проверки связи
        app.get("/ping", ctx -> ctx.result("Pong! Server is alive."));

        // Эндпоинт списка файлов (пока заглушка)
        app.get("/api/files", ctx -> {
            List<FileInfo> files = List.of(
                    new FileInfo("song1.flac", 1024),
                    new FileInfo("song2.flac", 2048)
            );
            ctx.json(files);
        });

        app.start(port);
        log.info("Server started on http://localhost:{}", port);
    }

    public void stop() {
        app.stop();
    }
}
