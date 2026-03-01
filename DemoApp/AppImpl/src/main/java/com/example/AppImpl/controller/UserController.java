package com.example.AppImpl.controller;

import com.example.AppImpl.dto.CustomResponse;
import com.example.AppImpl.dto.UserDto;
import com.example.AppImpl.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User API", description = "APIs for managing users")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private  final UserService service;

    @Operation(summary = "Create User", description = "Creates a new user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/save",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomResponse<UserDto>> createUser(
            @Valid @RequestBody UserDto dto) {
        log.info("GET /api/v1/users/save");
        UserDto savedUser = service.createUser(dto);
        return new ResponseEntity<>(
                new CustomResponse<>(true, "User created successfully", savedUser),
                HttpStatus.CREATED);
    }

    @Operation(summary = "Get User By ID", description = "Fetches user by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User fetched successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping( value = "/get/{id}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomResponse<UserDto>> getUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long id) {
        log.info("GET /api/v1/users/get/{id}", id);
        UserDto user = service.getUserById(id);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "User fetched successfully", user));
    }


    @Operation(summary = "Get User By Email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping(value = "/email/{email}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomResponse<UserDto>> getUserByEmail(
            @Parameter(description = "User email", required = true)
            @PathVariable String email) {

        log.info("GET /api/v1/users/email/{}", email);
        UserDto user = service.getUserByEmail(email);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "User fetched successfully", user));
    }


}