package com.example.AppImpl.service.impl;

import com.example.AppImpl.dto.UserDto;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.exceptions.DataFetchException;
import com.example.AppImpl.exceptions.DataPersistenceException;
import com.example.AppImpl.exceptions.DuplicateResourceException;
import com.example.AppImpl.exceptions.ResourceNotFoundException;
import com.example.AppImpl.repository.UserRepository;
import com.example.AppImpl.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    private  final ModelMapper mapper;

    /**
     * @param userDto
     * @return UserDto
     */
    @Override
    public UserDto createUser(UserDto userDto) {
        log.info("Starting user creation for email: {}", userDto.getEmail());
        try {
            // Duplicate email check
            if (repository.existsByEmail(userDto.getEmail())) {
                log.warn("User creation failed because email already exists: {}", userDto.getEmail());
                throw new DuplicateResourceException(
                        "Email already exists: " + userDto.getEmail());
            }
            log.info("Email is available, mapping and saving user with email: {}", userDto.getEmail());

            User user = mapper.map(userDto, User.class);
            User savedUser = repository.save(user);
            log.info("User created successfully with id: {} and email: {}", savedUser.getId(), savedUser.getEmail());
            return mapper.map(savedUser, UserDto.class);

        } catch (DuplicateResourceException ex) {
            log.warn("Duplicate resource exception during user creation for email: {}", userDto.getEmail());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Database constraint violation during user creation for email: {}, error: {}", userDto.getEmail(), ex.getMessage());
            throw new DataPersistenceException(
                    "Failed to create user due to a data constraint. Please check your input.", ex);
        } catch (DataAccessException ex) {
            log.error("Database access error during user creation for email: {}, error: {}", userDto.getEmail(), ex.getMessage(), ex);
            throw new DataPersistenceException(
                    "Failed to create user due to a database error. Please try again.", ex);
        }
    }


    /**
     *
     * @param id
     * @return UserDto
     */
    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        try {
            User user = repository.findById(id)
                    .orElseThrow(() -> {
                        log.error("User not found in database for id: {}", id);
                        return new ResourceNotFoundException("User not found with id: " + id);
                    });
            log.info("User found successfully with id: {} and email: {}", user.getId(), user.getEmail());
            return mapper.map(user, UserDto.class);
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching user with id: {}, message: {}", id, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching user with id: {}, error: {}", id, ex.getMessage(), ex);
            throw new DataFetchException(
                    "Failed to fetch user due to a database error. Please try again.", ex);
        }
    }

    /**
     *
     * @param email
     * @return UserDto
     */
    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);

        try {
            User user = repository.findByEmail(email)
                    .orElseThrow(() -> {
                        log.error("User not found in database for email: {}", email);
                        return new ResourceNotFoundException("User not found with email: " + email);
                    });

            log.info("User found successfully with id: {} for email: {}", user.getId(), email);
            return mapper.map(user, UserDto.class);
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching user with email: {}, message: {}", email, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching user with email: {}, error: {}", email, ex.getMessage(), ex);
            throw new DataFetchException(
                    "Failed to fetch user by email due to a database error. Please try again.", ex);
        }
    }
}