package com.musicsync.agent;

import com.musicsync.agent.server.SyncServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting Music Sync Desktop Agent...");

        SyncServer server = new SyncServer();
        server.start(7070); // Порт 7070

        // Чтобы приложение не закрывалось сразу
        // В будущем здесь будет логика WatchService
    }
}