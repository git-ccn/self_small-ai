package com.example.demo.controller;

import com.example.demo.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis测试控制器
 * 
 * @author demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/redis")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class RedisController {

    private final RedisService redisService;

    /**
     * 设置键值对
     * 
     * @param key 键
     * @param value 值
     * @return 操作结果
     */
    @PostMapping("/set")
    public ResponseEntity<Map<String, Object>> set(@RequestParam String key, @RequestParam String value) {
        try {
            redisService.set(key, value);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "设置成功");
            response.put("key", key);
            response.put("value", value);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis设置失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 设置带过期时间的键值对
     * 
     * @param key 键
     * @param value 值
     * @param timeout 过期时间（秒）
     * @return 操作结果
     */
    @PostMapping("/set-with-expire")
    public ResponseEntity<Map<String, Object>> setWithExpire(
            @RequestParam String key, 
            @RequestParam String value, 
            @RequestParam(defaultValue = "60") long timeout) {
        try {
            redisService.set(key, value, timeout, TimeUnit.SECONDS);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "设置成功");
            response.put("key", key);
            response.put("value", value);
            response.put("expire", timeout + "秒");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis设置失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取值
     * 
     * @param key 键
     * @return 值
     */
    @GetMapping("/get/{key}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String key) {
        try {
            Object value = redisService.get(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("key", key);
            response.put("value", value);
            response.put("exists", value != null);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis获取失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 删除键
     * 
     * @param key 键
     * @return 操作结果
     */
    @DeleteMapping("/delete/{key}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String key) {
        try {
            boolean deleted = redisService.delete(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", deleted ? "删除成功" : "键不存在");
            response.put("key", key);
            response.put("deleted", deleted);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis删除失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 检查键是否存在
     * 
     * @param key 键
     * @return 检查结果
     */
    @GetMapping("/exists/{key}")
    public ResponseEntity<Map<String, Object>> exists(@PathVariable String key) {
        try {
            boolean exists = redisService.hasKey(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "检查完成");
            response.put("key", key);
            response.put("exists", exists);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis检查键是否存在失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取过期时间
     * 
     * @param key 键
     * @return 过期时间
     */
    @GetMapping("/expire/{key}")
    public ResponseEntity<Map<String, Object>> getExpire(@PathVariable String key) {
        try {
            long expire = redisService.getExpire(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取过期时间成功");
            response.put("key", key);
            response.put("expire", expire);
            response.put("expireText", expire == -1 ? "永不过期" : expire + "秒");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis获取过期时间失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 设置过期时间
     * 
     * @param key 键
     * @param timeout 过期时间（秒）
     * @return 操作结果
     */
    @PostMapping("/expire/{key}")
    public ResponseEntity<Map<String, Object>> setExpire(
            @PathVariable String key, 
            @RequestParam long timeout) {
        try {
            boolean success = redisService.expire(key, timeout, TimeUnit.SECONDS);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", success ? "设置过期时间成功" : "键不存在");
            response.put("key", key);
            response.put("timeout", timeout);
            response.put("set", success);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis设置过期时间失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 根据模式获取所有键
     * 
     * @param pattern 模式（默认为*）
     * @return 键列表
     */
    @GetMapping("/keys")
    public ResponseEntity<Map<String, Object>> keys(@RequestParam(defaultValue = "*") String pattern) {
        try {
            Set<String> keys = redisService.keys(pattern);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取键列表成功");
            response.put("pattern", pattern);
            response.put("keys", keys);
            response.put("count", keys.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis获取键列表失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 递增
     * 
     * @param key 键
     * @return 递增后的值
     */
    @PostMapping("/increment/{key}")
    public ResponseEntity<Map<String, Object>> increment(@PathVariable String key) {
        try {
            long value = redisService.increment(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "递增成功");
            response.put("key", key);
            response.put("value", value);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis递增失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 递减
     * 
     * @param key 键
     * @return 递减后的值
     */
    @PostMapping("/decrement/{key}")
    public ResponseEntity<Map<String, Object>> decrement(@PathVariable String key) {
        try {
            long value = redisService.decrement(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "递减成功");
            response.put("key", key);
            response.put("value", value);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis递减失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 批量删除键
     * 
     * @param keys 键列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Map<String, Object>> batchDelete(@RequestBody List<String> keys) {
        try {
            long deletedCount = redisService.delete(keys);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "批量删除成功");
            response.put("deletedCount", deletedCount);
            response.put("totalKeys", keys.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Redis批量删除失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取Redis信息
     * 
     * @return Redis信息
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getRedisInfo() {
        try {
            // 获取键数量
            Set<String> allKeys = redisService.keys("*");
            int totalKeys = allKeys.size();
            
            // 获取数据库大小（这里简化处理）
            Map<String, Object> info = new HashMap<>();
            info.put("totalKeys", totalKeys);
            info.put("status", "connected");
            info.put("timestamp", System.currentTimeMillis());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取Redis信息成功");
            response.put("data", info);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取Redis信息失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 清空所有键
     * 
     * @return 清空结果
     */
    @DeleteMapping("/flushall")
    public ResponseEntity<Map<String, Object>> flushAll() {
        try {
            Set<String> allKeys = redisService.keys("*");
            long deletedCount = 0;
            
            if (!allKeys.isEmpty()) {
                deletedCount = redisService.delete(allKeys.stream().toList());
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "清空所有键成功");
            response.put("deletedCount", deletedCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("清空Redis失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取键的详细信息
     * 
     * @param key 键
     * @return 键的详细信息
     */
    @GetMapping("/key-info/{key}")
    public ResponseEntity<Map<String, Object>> getKeyInfo(@PathVariable String key) {
        try {
            Object value = redisService.get(key);
            boolean exists = redisService.hasKey(key);
            long expire = redisService.getExpire(key);
            
            Map<String, Object> keyInfo = new HashMap<>();
            keyInfo.put("key", key);
            
            // 处理大数据的显示
            if (value != null) {
                String valueStr = value.toString();
                if (valueStr.length() > 1000) {
                    // 如果值太长，只显示前500个字符
                    keyInfo.put("value", valueStr.substring(0, 500) + "... (截断显示，总长度: " + valueStr.length() + " 字符)");
                    keyInfo.put("fullValue", valueStr);
                } else {
                    keyInfo.put("value", valueStr);
                }
                keyInfo.put("type", value.getClass().getSimpleName());
                keyInfo.put("size", valueStr.length());
            } else {
                keyInfo.put("value", null);
                keyInfo.put("type", "null");
                keyInfo.put("size", 0);
            }
            
            keyInfo.put("exists", exists);
            keyInfo.put("expire", expire);
            keyInfo.put("expireText", expire == -1 ? "永不过期" : expire + "秒");
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取键信息成功");
            response.put("data", keyInfo);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取键信息失败: key={}, error={}", key, e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取键信息失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
}
