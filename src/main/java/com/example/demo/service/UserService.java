package com.example.demo.service;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务接口
 * 
 * @author demo
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建的用户
     */
    User createUser(User user);

    /**
     * 根据ID查找用户
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    Optional<User> findById(Long id);

    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱
     * @return 用户信息
     */
    Optional<User> findByEmail(String email);

    /**
     * 更新用户信息
     * 
     * @param user 用户信息
     * @return 更新后的用户
     */
    User updateUser(User user);

    /**
     * 删除用户
     * 
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 获取所有用户
     * 
     * @return 用户列表
     */
    List<User> getAllUsers();

    /**
     * 分页获取用户
     * 
     * @param pageable 分页参数
     * @return 用户分页数据
     */
    Page<User> getUsers(Pageable pageable);

    /**
     * 根据状态获取用户列表
     * 
     * @param status 用户状态
     * @return 用户列表
     */
    List<User> getUsersByStatus(User.UserStatus status);

    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 统计活跃用户数量
     * 
     * @return 活跃用户数量
     */
    long countActiveUsers();

    /**
     * 搜索用户
     * 
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<User> searchUsers(String keyword, Pageable pageable);

    /**
     * 批量删除用户
     * 
     * @param ids 用户ID列表
     * @return 删除的用户数量
     */
    int batchDeleteUsers(List<Long> ids);

    /**
     * 更新用户状态
     * 
     * @param id 用户ID
     * @param status 新状态
     * @return 更新后的用户
     */
    User updateUserStatus(Long id, User.UserStatus status);
}
