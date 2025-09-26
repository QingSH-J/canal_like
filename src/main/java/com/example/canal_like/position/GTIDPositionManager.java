package com.example.canal_like.position;

import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;


@Component
@Slf4j
public class GTIDPositionManager{

    private final StringRedisTemplate redisTemplate;

    public GTIDPositionManager(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveGTIDPosition(String gtidSet){
        if(gtidSet == null){
            return;
        }
        try {
            redisTemplate.opsForValue().set("mysql:gtid_position", gtidSet);
        } catch (Exception e) {
            log.error("Error saving GTID position: {}", e.getMessage());
        }
    }

    public Optional<String> getGTIDPosition(){
        try {
            String gtidSet = redisTemplate.opsForValue().get("mysql:gtid_position");
            return Optional.ofNullable(gtidSet);
        } catch (Exception e) {
            log.error("Error retrieving GTID position: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
