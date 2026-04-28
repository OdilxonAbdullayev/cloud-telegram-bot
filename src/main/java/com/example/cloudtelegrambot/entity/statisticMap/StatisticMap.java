package com.example.cloudtelegrambot.entity.statisticMap;

import lombok.Data;

@Data
public class StatisticMap {
    private Long all_user_count;
    private Long active_user_count;
    private Long deleted_user_count;
    private Long block_user_count;
    private Long premium_user_count;

    public StatisticMap(
            Object allUsersCnt,
            Object activeUsersCnt,
            Object deletedUsersCnt,
            Object premiumUsersCnt,
            Object blockedUsersCnt
    ) {
        this.premium_user_count = toLong(premiumUsersCnt);
        this.active_user_count = toLong(activeUsersCnt);
        this.block_user_count = toLong(blockedUsersCnt);
        this.deleted_user_count = toLong(deletedUsersCnt);
        this.all_user_count = toLong(allUsersCnt);
    }


    private Long toLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).longValue();
        return -0L;
    }

}
