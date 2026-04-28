package com.example.cloudtelegrambot.service.user;

import com.example.cloudtelegrambot.entity.statisticMap.StatisticMap;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.repository.user.UserRepository;
import com.example.cloudtelegrambot.service.base.BaseService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Getter
@Service
@RequiredArgsConstructor
public class UserService implements BaseService<UserEntity, Long, UserRepository> {
    private final UserRepository repository;


    public List<UserEntity> findByRole(UserRole userRole) {
        return repository.findByRole(userRole);
    }

    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    public StatisticMap getStatisticMap() {
        return getRepository().getStatisticMap();
    }

}
