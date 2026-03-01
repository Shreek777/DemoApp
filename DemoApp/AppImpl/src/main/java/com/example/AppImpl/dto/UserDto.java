package com.example.AppImpl.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "User Data Transfer Object")
public class UserDto implements Serializable {

    @Schema(description = "User ID", example = "101")
    private Long id;

    @NotBlank(message = "Name must not be blank")
    @Size(min = 3, max = 30, message = "Name must be between 3 and 30 characters")
    @Schema(description = "User full name", example = "Rahul Sharma")
    private String name;

    @NotBlank(message = "Email must not be blank")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$", message = "Email must be a valid format)")
    @Schema(description = "User email address", example = "rahul@gmail.com")
    private String email;
}

