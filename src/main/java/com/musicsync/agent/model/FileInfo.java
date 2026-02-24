package com.musicsync.agent.model;

public record FileInfo(
        String name,
        String path,
        long size,
        String hash,
        long lastModified) {

    public FileInfo(
            String name,
            String path,
            long size,
            //String hash,
            long lastModified) {
        //TODO
        this(
                name,
                path,
                size,
                "todo",
                lastModified);
    }
}
