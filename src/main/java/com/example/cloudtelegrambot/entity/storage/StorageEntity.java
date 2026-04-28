package com.example.cloudtelegrambot.entity.storage;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`storage`")
@EqualsAndHashCode(callSuper = true)
public class StorageEntity extends BaseEntity<Long> {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StorageType type; // IMAGE, VIDEO, FILE

    @Column(nullable = false)
    private Integer messageId;

    @Column(nullable = false)
    private boolean isFavorite;

    private LocalDateTime createdAt;
}