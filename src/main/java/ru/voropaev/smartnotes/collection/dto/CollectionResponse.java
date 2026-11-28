package ru.voropaev.smartnotes.collection.dto;

import ru.voropaev.smartnotes.collection.NoteCollection;

import java.time.Instant;

public record CollectionResponse(
        Long id,
        String name,
        String description,
        Instant createdAt
) {
    public static CollectionResponse from(NoteCollection entity) {
        return new CollectionResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}