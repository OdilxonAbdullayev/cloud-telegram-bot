package com.example.cloudtelegrambot.repository.user;

import com.example.cloudtelegrambot.entity.statisticMap.StatisticMap;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.repository.base.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends BaseRepository<UserEntity, Long> {

    List<UserEntity> findByRole(UserRole role);
    boolean existsByUsername(String username);

    @Query(value = """
                SELECT COUNT(*) AS "ALL_USER_COUNT",
                               SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END) AS "ACTIVE_USER_COUNT",
                               SUM(CASE WHEN status = 'DELETED' THEN 1 ELSE 0 END) AS "DELETED_USER_COUNT",
                               SUM(CASE WHEN user_type = 'PREMIUM' THEN 1 ELSE 0 END) AS "PREMIUM_USER_COUNT",
                               SUM(CASE WHEN status = 'BLOCKED' THEN 1 ELSE 0 END) AS "BLOCK_USER_COUNT"
                        from users
            """, nativeQuery = true)
    StatisticMap getStatisticMap();

}
