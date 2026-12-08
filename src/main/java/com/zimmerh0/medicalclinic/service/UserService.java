package com.zimmerh0.medicalclinic.service;

import com.zimmerh0.medicalclinic.dto.user.CreateUserCommand;
import com.zimmerh0.medicalclinic.dto.user.UpdateUserCommand;
import com.zimmerh0.medicalclinic.exception.UserAlreadyExistsException;
import com.zimmerh0.medicalclinic.exception.UserNotFoundException;
import com.zimmerh0.medicalclinic.repository.DoctorRepository;
import com.zimmerh0.medicalclinic.repository.PatientRepository;
import com.zimmerh0.medicalclinic.repository.UserRepository;
import com.zimmerh0.medicalclinic.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Fetching users: {}", pageable);
        return userRepository.findAll(pageable);
    }

    public User getUserById(Long id) {
        log.debug("Fetching user with ID {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public User addUser(CreateUserCommand command) {
        log.info("Creating user");
        validateEmailAvailable(command.email());
        User user = new User(command.email(), command.password());
        User savedUser = userRepository.save(user);
        log.info("Created user with ID {}", savedUser.getId());
        return savedUser;
    }

    @Transactional
    public User updateUserById(Long id, UpdateUserCommand command) {
        log.info("Updating user with ID {}", id);
        User user = getUserById(id);
        if (!user.getEmail().equals(command.email())) {
            validateEmailAvailable(command.email());
        }
        user.update(command);
        User updatedUser = userRepository.save(user);
        log.info("Updated user with ID {}", updatedUser.getId());
        return updatedUser;
    }

    @Transactional
    public void deleteUserById(Long id) {
        log.info("Deleting user with ID {}", id);
        User user = getUserById(id);
        if (patientRepository.existsByUser_Id(id) || doctorRepository.existsByUserId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User has a patient or doctor profile");
        }
        userRepository.delete(user);
        log.info("Deleted user with ID {}", id);
    }

    private void validateEmailAvailable(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email);
        }
    }
}
