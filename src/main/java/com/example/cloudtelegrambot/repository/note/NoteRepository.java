package com.example.cloudtelegrambot.repository.note;

import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.repository.base.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends BaseRepository<NoteEntity, Long> {
    List<NoteEntity> findByUserId(Long id);
}
