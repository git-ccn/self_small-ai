package com.example.demo.service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务接口
 * 
 * @author demo
 * @since 1.0.0
 */
public interface RedisService {

    /**
     * 设置键值对
     * 
     * @param key 键
     * @param value 值
     */
    void set(String key, Object value);

    /**
     * 设置键值对，带过期时间
     * 
     * @param key 键
     * @param value 值
     * @param timeout 过期时间
     * @param unit 时间单位
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 获取值
     * 
     * @param key 键
     * @return 值
     */
    Object get(String key);

    /**
     * 获取指定类型的值
     * 
     * @param key 键
     * @param clazz 类型
     * @return 值
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 删除键
     * 
     * @param key 键
     * @return 是否删除成功
     */
    boolean delete(String key);

    /**
     * 批量删除键
     * 
     * @param keys 键列表
     * @return 删除的数量
     */
    long delete(List<String> keys);

    /**
     * 检查键是否存在
     * 
     * @param key 键
     * @return 是否存在
     */
    boolean hasKey(String key);

    /**
     * 设置过期时间
     * 
     * @param key 键
     * @param timeout 过期时间
     * @param unit 时间单位
     * @return 是否设置成功
     */
    boolean expire(String key, long timeout, TimeUnit unit);

    /**
     * 获取过期时间
     * 
     * @param key 键
     * @return 过期时间（秒）
     */
    long getExpire(String key);

    /**
     * 根据模式获取所有键
     * 
     * @param pattern 模式
     * @return 键集合
     */
    Set<String> keys(String pattern);

    /**
     * 递增
     * 
     * @param key 键
     * @return 递增后的值
     */
    long increment(String key);

    /**
     * 递增指定值
     * 
     * @param key 键
     * @param delta 增量
     * @return 递增后的值
     */
    long increment(String key, long delta);

    /**
     * 递减
     * 
     * @param key 键
     * @return 递减后的值
     */
    long decrement(String key);

    /**
     * 递减指定值
     * 
     * @param key 键
     * @param delta 减量
     * @return 递减后的值
     */
    long decrement(String key, long delta);
}
