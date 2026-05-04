package com.zq.renovation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.renovation.common.dto.LoginDTO;
import com.zq.renovation.common.dto.LoginResultDTO;
import com.zq.renovation.common.exception.BusinessException;
import com.zq.renovation.common.exception.ErrorCode;
import com.zq.renovation.common.util.JwtUtil;
import com.zq.renovation.dao.mapper.UserMapper;
import com.zq.renovation.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public LoginResultDTO login(LoginDTO loginDTO) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, loginDTO.getUsername())
        );

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        if (user.getEnabled() != null && user.getEnabled() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole().name());

        return LoginResultDTO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .token(token)
                .build();
    }

    public User getCurrentUser(Long userId) {
        return userMapper.selectById(userId);
    }
}
