package com.lcy.lt.redis;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {

    @Autowired
    RedisTemplate redisTemplate;


    void setObject(String key, Object obj) {
        redisTemplate.opsForValue().set(key, obj);
    }

    void setObject(String key, Object obj,long timeout,TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, obj,timeout,timeUnit);
    }

    Object getObject(String key) {


        return redisTemplate.opsForValue().get(key);

    }

    void delete(String key) {

        if (redisTemplate.hasKey(key)) {

            redisTemplate.delete(key);
        }
    }

    void expire(String key, long time, TimeUnit timeUnit) {
        redisTemplate.expire(key, time, timeUnit);
    }

    boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public <T1, T2> void setHash(String key, Map<T1, T2> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    public <T1, T2> Map<T1, T2> getHash(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    public <T1, T2> void setHashValue(String key, T1 hashkey, T2 obj) {
        redisTemplate.opsForHash().put(key, hashkey, obj);
    }


    public <T> Object getHashValue(String key, T hashkey) {
        return redisTemplate.opsForHash().get(key, hashkey);
    }

    public <T> Object multiGetHashValue(String key, List<T> hashkeys) {
        return redisTemplate.opsForHash().multiGet(key, hashkeys);
    }

    public <T> Object multiGetValue(List<T> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }


    public boolean hasHashKey(String key, Object hashkey) {
        return redisTemplate.opsForHash().hasKey(key, hashkey);
    }


    public <T> void setList(String key, List<T> list) {
        redisTemplate.opsForList().rightPushAll(key, list);
    }

    void setListValue(String key, int index, Object obj) {
        redisTemplate.opsForList().set(key, index, obj);
    }

    public <T> List<T> getList(String key) {
        return redisTemplate.boundListOps(key).range(0, -1);
    }


}
