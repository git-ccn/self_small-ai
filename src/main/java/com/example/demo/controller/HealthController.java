package com.example.demo.controller;

import com.example.demo.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import java.lang.management.ThreadMXBean;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 * 
 * @author demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class HealthController {

    private final RedisService redisService;

    /**
     * 应用健康检查
     * 
     * @return 健康状态
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查Redis连接
            boolean redisHealthy = checkRedisHealth();
            
            response.put("status", "UP");
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            response.put("application", "demo-application");
            response.put("version", "1.0.0");
            
            Map<String, Object> components = new HashMap<>();
            components.put("redis", redisHealthy ? "UP" : "DOWN");
            response.put("components", components);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("健康检查失败: {}", e.getMessage());
            
            response.put("status", "DOWN");
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            response.put("error", e.getMessage());
            
            return ResponseEntity.status(503).body(response);
        }
    }

    /**
     * 简单健康检查
     * 
     * @return 简单状态
     */
    @GetMapping("/simple")
    public ResponseEntity<Map<String, String>> simpleHealth() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "应用运行正常");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return ResponseEntity.ok(response);
    }

    /**
     * 获取系统详细信息
     * 
     * @return 系统详细信息
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        try {
            Map<String, Object> systemInfo = new HashMap<>();
            
            // 基本系统信息
            systemInfo.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            systemInfo.put("application", "demo-application");
            systemInfo.put("version", "1.0.0");
            
            // JVM信息
            RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
            systemInfo.put("jvm", Map.of(
                "name", runtimeBean.getVmName(),
                "version", runtimeBean.getVmVersion(),
                "vendor", runtimeBean.getVmVendor(),
                "uptime", runtimeBean.getUptime(),
                "uptimeText", formatUptime(runtimeBean.getUptime())
            ));
            
            // 内存信息
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
            long heapMax = memoryBean.getHeapMemoryUsage().getMax();
            long nonHeapUsed = memoryBean.getNonHeapMemoryUsage().getUsed();
            
            systemInfo.put("memory", Map.of(
                "heapUsed", heapUsed,
                "heapMax", heapMax,
                "heapUsedMB", heapUsed / 1024 / 1024,
                "heapMaxMB", heapMax / 1024 / 1024,
                "heapUsagePercent", (double) heapUsed / heapMax * 100,
                "nonHeapUsed", nonHeapUsed,
                "nonHeapUsedMB", nonHeapUsed / 1024 / 1024
            ));
            
            // 线程信息
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            systemInfo.put("threads", Map.of(
                "current", threadBean.getThreadCount(),
                "peak", threadBean.getPeakThreadCount(),
                "daemon", threadBean.getDaemonThreadCount(),
                "totalStarted", threadBean.getTotalStartedThreadCount()
            ));
            
            // 操作系统信息
            systemInfo.put("os", Map.of(
                "name", System.getProperty("os.name"),
                "version", System.getProperty("os.version"),
                "arch", System.getProperty("os.arch"),
                "processors", Runtime.getRuntime().availableProcessors()
            ));
            
            // Redis状态
            boolean redisHealthy = checkRedisHealth();
            systemInfo.put("redis", Map.of(
                "status", redisHealthy ? "UP" : "DOWN",
                "healthy", redisHealthy
            ));
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取系统信息成功");
            response.put("data", systemInfo);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取系统信息失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取系统性能指标
     * 
     * @return 性能指标
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        try {
            Map<String, Object> metrics = new HashMap<>();
            
            // 内存使用率
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
            long heapMax = memoryBean.getHeapMemoryUsage().getMax();
            double heapUsagePercent = (double) heapUsed / heapMax * 100;
            
            // 线程数
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            int threadCount = threadBean.getThreadCount();
            
            // 运行时间
            RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
            long uptime = runtimeBean.getUptime();
            
            metrics.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            metrics.put("memory", Map.of(
                "heapUsagePercent", Math.round(heapUsagePercent * 100.0) / 100.0,
                "heapUsedMB", heapUsed / 1024 / 1024,
                "heapMaxMB", heapMax / 1024 / 1024
            ));
            metrics.put("threads", Map.of(
                "count", threadCount,
                "peak", threadBean.getPeakThreadCount()
            ));
            metrics.put("uptime", Map.of(
                "milliseconds", uptime,
                "formatted", formatUptime(uptime)
            ));
            
            // Redis性能
            boolean redisHealthy = checkRedisHealth();
            metrics.put("redis", Map.of(
                "status", redisHealthy ? "UP" : "DOWN",
                "healthy", redisHealthy
            ));
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取性能指标成功");
            response.put("data", metrics);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取性能指标失败: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 检查Redis健康状态
     * 
     * @return Redis是否健康
     */
    private boolean checkRedisHealth() {
        try {
            // 尝试设置和获取一个测试键
            String testKey = "health:check:" + System.currentTimeMillis();
            String testValue = "test";
            
            redisService.set(testKey, testValue, 10, java.util.concurrent.TimeUnit.SECONDS);
            Object retrievedValue = redisService.get(testKey);
            
            // 清理测试键
            redisService.delete(testKey);
            
            return testValue.equals(retrievedValue);
        } catch (Exception e) {
            log.error("Redis健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 格式化运行时间
     * 
     * @param uptime 运行时间（毫秒）
     * @return 格式化后的时间
     */
    private String formatUptime(long uptime) {
        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return String.format("%d天 %d小时 %d分钟", days, hours % 24, minutes % 60);
        } else if (hours > 0) {
            return String.format("%d小时 %d分钟", hours, minutes % 60);
        } else if (minutes > 0) {
            return String.format("%d分钟 %d秒", minutes, seconds % 60);
        } else {
            return String.format("%d秒", seconds);
        }
    }
}
