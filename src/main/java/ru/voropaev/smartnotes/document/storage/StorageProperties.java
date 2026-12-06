package ru.voropaev.smartnotes.document.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "smart-notes.storage")
public record StorageProperties(Path root) { }
