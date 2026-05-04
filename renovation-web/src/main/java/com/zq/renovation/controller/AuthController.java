package com.zq.renovation.controller;

import com.zq.renovation.common.dto.LoginDTO;
import com.zq.renovation.common.dto.LoginResultDTO;
import com.zq.renovation.common.result.Result;
import com.zq.renovation.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResultDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginResultDTO result = authService.login(loginDTO);
        return Result.success("登录成功", result);
    }
}
