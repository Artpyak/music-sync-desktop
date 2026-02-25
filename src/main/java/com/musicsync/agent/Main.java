package com.musicsync.agent;

import com.musicsync.agent.server.SyncServer;
import com.musicsync.agent.service.MusicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting Music Sync Desktop Agent...");

        String musicPath = "C:\\Users\\Arthur\\Desktop\\[Album] VA – 超かぐや姫! [2026.01.23][Hi-Res FLAC]"; // Твой путь к музыке
        int port = 7070;
        String host = "0.0.0.0"; // Слушаем все интерфейсы

        MusicService musicService = new MusicService(musicPath);
        SyncServer server = new SyncServer(musicService);
        server.start(7070); // Теперь внутри вызовется start("0.0.0.0", 7070)

        log.info("Agent is running on http://{}:{}", host, port);
        log.info("Local access: http://localhost:{}", port);
        log.info("Network access: http://<YOUR_IP>:{}", port);

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }
}