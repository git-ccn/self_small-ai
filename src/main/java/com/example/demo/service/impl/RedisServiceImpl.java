package com.example.demo.service.impl;

import com.example.demo.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务实现类
 * 
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Redis设置键值对成功: key={}", key);
        } catch (Exception e) {
            log.error("Redis设置键值对失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            log.debug("Redis设置键值对成功: key={}, timeout={}{}", key, timeout, unit);
        } catch (Exception e) {
            log.error("Redis设置键值对失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Redis获取值: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Redis获取值失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                log.debug("Redis获取指定类型值: key={}, type={}", key, clazz.getSimpleName());
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("Redis获取指定类型值失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("Redis删除键: key={}, result={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis删除键失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long delete(List<String> keys) {
        try {
            Long result = redisTemplate.delete(keys);
            log.debug("Redis批量删除键: keys={}, count={}", keys, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("Redis批量删除键失败: keys={}, error={}", keys, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public boolean hasKey(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            log.debug("Redis检查键是否存在: key={}, exists={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis检查键是否存在失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            log.debug("Redis设置过期时间: key={}, timeout={}{}", key, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis设置过期时间失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long getExpire(String key) {
        try {
            Long result = redisTemplate.getExpire(key);
            log.debug("Redis获取过期时间: key={}, expire={}s", key, result);
            return result != null ? result : -1;
        } catch (Exception e) {
            log.error("Redis获取过期时间失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public Set<String> keys(String pattern) {
        try {
            Set<String> result = redisTemplate.keys(pattern);
            log.debug("Redis根据模式获取键: pattern={}, keys={}", pattern, result);
            return result;
        } catch (Exception e) {
            log.error("Redis根据模式获取键失败: pattern={}, error={}", pattern, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long increment(String key) {
        try {
            Long result = redisTemplate.opsForValue().increment(key);
            log.debug("Redis递增: key={}, result={}", key, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("Redis递增失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            log.debug("Redis递增指定值: key={}, delta={}, result={}", key, delta, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("Redis递增指定值失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long decrement(String key) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key);
            log.debug("Redis递减: key={}, result={}", key, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("Redis递减失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    @Override
    public long decrement(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            log.debug("Redis递减指定值: key={}, delta={}, result={}", key, delta, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("Redis递减指定值失败: key={}, error={}", key, e.getMessage());
            throw new RuntimeException("Redis操作失败", e);
        }
    }
}
