package com.musicsync.agent.model;

public record FileInfo(String name, long size, String hash) {

    public FileInfo(String name, long size) {
        //TODO
        this(name, size, "todo");
    }
}
