package com.zq.renovation.common.dto;

import com.zq.renovation.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResultDTO {

    private Long userId;
    private String username;
    private String realName;
    private UserRole role;
    private String token;
}
