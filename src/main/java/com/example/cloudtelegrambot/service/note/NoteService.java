package com.example.cloudtelegrambot.service.note;

import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.repository.note.NoteRepository;
import com.example.cloudtelegrambot.service.base.BaseService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Getter
@Service
@RequiredArgsConstructor
public class NoteService implements BaseService<NoteEntity, Long, NoteRepository> {
    private final NoteRepository repository;

    public List<NoteEntity> findByUserId(Long id) {
        return repository.findByUserId(id);
    }

}
