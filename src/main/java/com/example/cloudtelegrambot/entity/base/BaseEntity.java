package com.example.cloudtelegrambot.entity.base;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@MappedSuperclass
public abstract class BaseEntity<ID> {
    private LocalDateTime created_date;
    private LocalDateTime updated_date;

    protected abstract ID getId();

    @PrePersist
    public void prePersist() {
        created_date = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updated_date = LocalDateTime.now();
    }

}
