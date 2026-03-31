package com.example.demo.dto;

import com.example.demo.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 用户更新DTO
 * 用于更新用户信息，不包含密码字段
 * 
 * @author demo
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    private String username;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phone;

    private User.UserStatus status;

    /**
     * 转换为User实体
     * 
     * @param id 用户ID
     * @return User实体
     */
    public User toUser(Long id) {
        return User.builder()
            .id(id)
            .username(this.username)
            .email(this.email)
            .nickname(this.nickname)
            .phone(this.phone)
            .status(this.status != null ? this.status : User.UserStatus.ACTIVE)
            .build();
    }
}
