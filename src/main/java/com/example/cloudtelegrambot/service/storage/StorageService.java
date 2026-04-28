package com.example.cloudtelegrambot.service.storage;

import com.example.cloudtelegrambot.entity.storage.StorageEntity;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.repository.storage.StorageRepository;
import com.example.cloudtelegrambot.service.base.BaseService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;


@Getter
@Service
@RequiredArgsConstructor
public class StorageService implements BaseService<StorageEntity, Long, StorageRepository> {
    private final StorageRepository repository;

    public String getUserStatistics(Long userId) {

        // 📦 TOTAL BY TYPE
        long image = repository.countByUserIdAndType(userId, StorageType.IMAGE);
        long video = repository.countByUserIdAndType(userId, StorageType.VIDEO);
        long file = repository.countByUserIdAndType(userId, StorageType.FILE);
        long audio = repository.countByUserIdAndType(userId, StorageType.AUDIO);
        long pass = repository.countByUserIdAndType(userId, StorageType.PASSWORD);

        // 📅 TIME STATS
        LocalDateTime now = LocalDateTime.now();

        long today = repository.countByUserIdAndCreatedAtAfter(
                userId,
                now.toLocalDate().atStartOfDay()
        );

        long week = repository.countByUserIdAndCreatedAtAfter(
                userId,
                now.minusDays(7)
        );

        long month = repository.countByUserIdAndCreatedAtAfter(
                userId,
                now.minusDays(30)
        );

        return """
                📊 Saqlash statistikasi

                🖼 Rasm - %d
                🎬 Video - %d
                📄 Fayl - %d
                🎵 Audio - %d
                🔑 Parol - %d

                ----------------------------------

                📅 Bugun: %d ta saqlangan
                📆 Oxirgi hafta: %d ta saqlangan
                🗓 Oxirgi oy: %d ta saqlangan
                """.formatted(
                image, video, file, audio, pass,
                today, week, month
        );
    }

    public long countByUserIdAndType(Long userId, StorageType storageType) {
        return repository.countByUserIdAndType(userId, storageType);
    }

    public List<StorageEntity> findByUserIdAndIsFavoriteTrue(Long id) {
        return repository.findByUserIdAndIsFavoriteTrue(id);
    }

    public long countByUserIdAndIsFavoriteTrueAndType(Long userId, StorageType type) {
        return repository.countByUserIdAndIsFavoriteTrueAndType(userId, type);
    }


    public Page<StorageEntity> findByUserIdAndIsFavoriteTrueAndType(Long userId, StorageType type, Pageable pageable) {
        return repository.findByUserIdAndIsFavoriteTrueAndType(userId, type, pageable);
    }

    public List<LocalDate> getDatesByUserAndType(Long userId, StorageType type) {

        List<StorageEntity> list = repository.findByUserIdAndType(userId, type);

        return list.stream()
                .map(s -> s.getCreatedAt().toLocalDate())
                .distinct()
                .sorted(Comparator.reverseOrder()) // eng yangi birinchi
                .toList();
    }


    public List<StorageEntity> findByUserIdAndTypeAndDate(Long userId, StorageType type, LocalDate date) {
        return repository.findByUserIdAndTypeAndDate(userId, type, date);
    }

}
