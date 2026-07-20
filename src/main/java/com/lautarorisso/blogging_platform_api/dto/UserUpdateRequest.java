package com.lautarorisso.blogging_platform_api.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @Size(max = 500)
    private String bio;
}
