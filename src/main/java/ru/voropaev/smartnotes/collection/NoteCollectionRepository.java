package ru.voropaev.smartnotes.collection;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteCollectionRepository extends JpaRepository<NoteCollection, Long> {

    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
