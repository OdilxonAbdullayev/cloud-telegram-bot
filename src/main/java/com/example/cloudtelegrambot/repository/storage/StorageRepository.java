package com.example.cloudtelegrambot.repository.storage;

import com.example.cloudtelegrambot.entity.storage.StorageEntity;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.repository.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StorageRepository extends BaseRepository<StorageEntity, Long> {
    List<StorageEntity> findByUserIdAndType(Long userId, StorageType type);

    long countByUserIdAndType(Long userId, StorageType type);

    List<StorageEntity> findByUserIdAndIsFavoriteTrue(Long id);

    long countByUserIdAndIsFavoriteTrueAndType(Long userId, StorageType type);

    long countByUserIdAndCreatedAtAfter(Long userId, LocalDateTime dateTime);

    Page<StorageEntity> findByUserIdAndIsFavoriteTrueAndType(Long userId, StorageType type, Pageable pageable);

    @Query("""
    SELECT s FROM StorageEntity s
    WHERE s.userId = :userId
      AND s.type = :type
      AND DATE(s.createdAt) = :date
    ORDER BY s.createdAt DESC
""")
    List<StorageEntity> findByUserIdAndTypeAndDate(
            Long userId,
            StorageType type,
            LocalDate date
    );}
