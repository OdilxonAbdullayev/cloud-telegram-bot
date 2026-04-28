package com.example.cloudtelegrambot.service.base;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import com.example.cloudtelegrambot.repository.base.BaseRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public interface BaseService<ENTITY extends BaseEntity<ID>, ID, REPOSITORY extends BaseRepository<ENTITY, ID>> {
    Logger _logger = LoggerFactory.getLogger(BaseService.class);

    REPOSITORY getRepository();

    @Transactional
    default void insert(ENTITY entity) {
        getRepository().save(entity);
        _logger.info("ROW INSERTED -> {}", entity);
    }

    @Transactional
    default void update(ENTITY entity) {
        getRepository().save(entity);
        _logger.info("ROW UPDATED -> {}", entity);
    }

    @Transactional
    default void delete(ID id) {
        getRepository().deleteById(id);
        _logger.debug("ROW DELETED id -> {}", id);
    }

    @Transactional
    default Optional<ENTITY> getOne(ID id) {
        Optional<ENTITY> data = getRepository().findById(id);
        _logger.info("SELECTED BY ID (id: {}) -> {}", id, data.orElse(null));
        return data;
    }

    @Transactional
    default List<ENTITY> getList() {
        _logger.info("SELECTED ALL");
        return getRepository().findAll();
    }


}
