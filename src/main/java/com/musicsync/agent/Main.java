package com.musicsync.agent;

import com.musicsync.agent.server.SyncServer;
import com.musicsync.agent.service.MusicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting Music Sync Desktop Agent...");

        // === НАСТРОЙКА ===
        // Укажи здесь путь к своей папке с музыкой
        // Для Windows используй двойные слеши или один прямой:
        // String musicPath = "D:\\Music";  или "D:/Music"
        // Для macOS/Linux: "/Users/username/Music"
        String musicPath = "C:\\Users\\Arthur\\Desktop\\[Album] VA – 超かぐや姫! [2026.01.23][Hi-Res FLAC]";
        // =================

        MusicService musicService = new MusicService(musicPath);
        SyncServer server = new SyncServer(musicService);
        server.start(7070);

        log.info("Agent is running. Press Ctrl+C to stop.");

        // Добавляем хук на корректное завершение работы
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }
}