package com.booklend.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    @NotBlank(message = "姓名不能为空")
    private String name;
    @NotBlank(message = "学号不能为空")
    private String studentNo;
    private String phone;
    private String avatar;
}
