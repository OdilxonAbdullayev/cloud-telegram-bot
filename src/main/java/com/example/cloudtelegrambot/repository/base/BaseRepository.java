package com.example.cloudtelegrambot.repository.base;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRepository<ENTITY extends BaseEntity<ID>, ID> extends JpaRepository<ENTITY, ID> {
}
