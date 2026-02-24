package com.musicsync.agent.service;

import com.musicsync.agent.model.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class MusicService {
    private static final Logger log = LoggerFactory.getLogger(MusicService.class);
    private final Path musicFolder;

    // Расширяем список поддерживаемых форматов
    //Вынести форматы
    private static final List<String> SUPPORTED_EXTENSIONS = List.of("flac", "mp3", "wav", "m4a", "ogg");

    public MusicService(String folderPath) {
        this.musicFolder = Paths.get(folderPath);
        // Проверка существования папки при старте
        if (!Files.exists(this.musicFolder)) {
            log.warn("Папка музыки не найдена! Путь: {}", folderPath);
            // Можно создать автоматически или оставить как есть для отладки
        }
        log.info("MusicService initialized with folder: {}", folderPath);
    }

    public List<FileInfo> scanFiles() {
        List<FileInfo> files = new ArrayList<>();

        if (!Files.exists(musicFolder)) {
            return files;
        }

        try {
            Files.walkFileTree(musicFolder, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String fileName = file.getFileName().toString().toLowerCase();

                    // Фильтруем по расширениям
                    boolean isSupported = SUPPORTED_EXTENSIONS.stream()
                            .anyMatch(ext -> fileName.endsWith("." + ext));

                    if (isSupported) {
                        // Сохраняем относительный путь от корневой папки музыки
                        String relativePath = musicFolder.relativize(file).toString();
                        files.add(new FileInfo(
                                file.getFileName().toString(),
                                relativePath,
                                attrs.size(),
                                attrs.lastModifiedTime().toMillis()
                        ));
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
            log.info("Scanned {} music files", files.size());
        } catch (IOException e) {
            log.error("Error scanning music folder", e);
        }

        return files;
    }

    public Path getMusicFolder() {
        return musicFolder;
    }
}
