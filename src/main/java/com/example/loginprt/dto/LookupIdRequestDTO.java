package com.example.loginprt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * [추가] 아이디 찾기 요청 DTO
 * - 현재는 이메일로만 지원 (추후 phone 필드 추가 가능)
 */
@Getter @Setter
public class LookupIdRequestDTO {

    @NotBlank
    @Email
    private String email;

    // [참고] 향후 확장용 (휴대폰으로도 찾기)
    // private String phone;
}
