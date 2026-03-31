package com.example.demo.service.impl;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务实现类
 * 
 * @author demo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User createUser(User user) {
        log.info("创建用户: {}", user.getUsername());
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在: " + user.getUsername());
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在: " + user.getEmail());
        }
        
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        log.debug("根据ID查找用户: {}", id);
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        log.debug("根据用户名查找用户: {}", username);
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        log.debug("根据邮箱查找用户: {}", email);
        return userRepository.findByEmail(email);
    }

    @Override
    public User updateUser(User user) {
        log.info("更新用户信息: {}", user.getId());
        
        if (!userRepository.existsById(user.getId())) {
            throw new RuntimeException("用户不存在: " + user.getId());
        }
        
        // 获取现有用户信息
        User existingUser = userRepository.findById(user.getId())
            .orElseThrow(() -> new RuntimeException("用户不存在: " + user.getId()));
        
        // 如果密码为空，保持原有密码
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            user.setPassword(existingUser.getPassword());
        }
        
        // 保持创建时间不变
        user.setCreatedAt(existingUser.getCreatedAt());
        
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("删除用户: {}", id);
        
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("用户不存在: " + id);
        }
        
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.debug("获取所有用户");
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> getUsers(Pageable pageable) {
        log.debug("分页获取用户: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByStatus(User.UserStatus status) {
        log.debug("根据状态获取用户: {}", status);
        return userRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        log.debug("统计活跃用户数量");
        return userRepository.countActiveUsers();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        log.debug("搜索用户: keyword={}, page={}, size={}", keyword, pageable.getPageNumber(), pageable.getPageSize());
        return userRepository.searchUsers(keyword, pageable);
    }

    @Override
    public int batchDeleteUsers(List<Long> ids) {
        log.info("批量删除用户: {}", ids);
        
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("用户ID列表不能为空");
        }
        
        int deletedCount = 0;
        for (Long id : ids) {
            if (userRepository.existsById(id)) {
                userRepository.deleteById(id);
                deletedCount++;
            }
        }
        
        return deletedCount;
    }

    @Override
    public User updateUserStatus(Long id, User.UserStatus status) {
        log.info("更新用户状态: id={}, status={}", id, status);
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在: " + id));
        
        user.setStatus(status);
        return userRepository.save(user);
    }
}
