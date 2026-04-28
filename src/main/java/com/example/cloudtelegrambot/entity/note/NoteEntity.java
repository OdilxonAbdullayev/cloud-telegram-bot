package com.example.cloudtelegrambot.entity.note;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`note`")
@EqualsAndHashCode(callSuper = true)
public class NoteEntity extends BaseEntity<Long> {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;
}
