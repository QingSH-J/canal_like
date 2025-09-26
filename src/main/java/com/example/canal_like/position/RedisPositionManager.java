package com.example.canal_like.position;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
public class RedisPositionManager implements PositionManager{

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public RedisPositionManager(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Value("${canal-like.redis.positionKey}")
    private String positionKey;
    @Override
    public void savePosition(BinLogPosition binLogPosition) {
        if(binLogPosition == null || binLogPosition.getFileName() == null){
            return;
        }
        try {
            String jsonPosition = objectMapper.writeValueAsString(binLogPosition);
            redisTemplate.opsForValue().set(positionKey, jsonPosition);
        } catch (Exception e) {
        }
    }

    @Override
    public Optional<BinLogPosition> getPosition() {
        try {
            String jsonPosition = redisTemplate.opsForValue().get(positionKey);
            if(jsonPosition == null){
                return Optional.empty();
            }
            BinLogPosition binLogPosition = objectMapper.readValue(jsonPosition, BinLogPosition.class);
            return Optional.of(binLogPosition);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    
}
