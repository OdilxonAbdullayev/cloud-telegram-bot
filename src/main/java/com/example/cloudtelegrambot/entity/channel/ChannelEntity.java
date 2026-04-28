package com.example.cloudtelegrambot.entity.channel;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`channel`")
@EqualsAndHashCode(callSuper = true)
public class ChannelEntity extends BaseEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long chatId;

    @ManyToOne
    @JoinColumn(name = "users_id", nullable = false)
    private UserEntity user;

    private LocalDateTime created_date;
}
