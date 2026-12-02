package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.LoginRequest;
import com.eventhub.eventhub.dto.SignupRequest;
import com.eventhub.eventhub.dto.UpdateProfileRequest;
import com.eventhub.eventhub.dto.UserResponse;
import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.exception.ResourceNotFoundException;
import com.eventhub.eventhub.exception.UnauthorizedException;
import com.eventhub.eventhub.model.Attendee;
import com.eventhub.eventhub.model.Organizer;
import com.eventhub.eventhub.model.User;
import com.eventhub.eventhub.model.enums.Role;
import com.eventhub.eventhub.repository.AttendeeRepository;
import com.eventhub.eventhub.repository.OrganizerRepository;
import com.eventhub.eventhub.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

/**
 * Handles user registration, credential verification, UID generation, and profile lookup.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 */
@Service
public class AuthService {

    private static final String UID_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AttendeeRepository attendeeRepository;
    private final OrganizerRepository organizerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       AttendeeRepository attendeeRepository,
                       OrganizerRepository organizerRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.attendeeRepository = attendeeRepository;
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse signup(SignupRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("An account with this email already exists.");
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());

        if (request.getRole() == Role.ATTENDEE) {
            if (isBlank(request.getPhone())) {
                throw new BusinessException("Phone number is required for Attendee registration.");
            }
            String uid = generateUniqueUid();
            Attendee attendee = new Attendee(
                    request.getName().trim(),
                    normalizedEmail,
                    passwordHash,
                    uid,
                    request.getPhone().trim()
            );
            Attendee saved = attendeeRepository.save(attendee);
            return toUserResponse(saved);
        }

        if (request.getRole() == Role.ORGANIZER) {
            if (isBlank(request.getOrganizationName()) || isBlank(request.getContactPhone())) {
                throw new BusinessException("Organization/Department name and contact phone are required for Organizer registration.");
            }
            Organizer organizer = new Organizer(
                    request.getName().trim(),
                    normalizedEmail,
                    passwordHash,
                    request.getOrganizationName().trim(),
                    request.getContactPhone().trim()
            );
            Organizer saved = organizerRepository.save(organizer);
            return toUserResponse(saved);
        }

        throw new BusinessException("Unsupported role.");
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        user.setName(request.getName().trim());

        if (user instanceof Attendee attendee) {
            if (isBlank(request.getPhone())) {
                throw new BusinessException("Phone number is required.");
            }
            attendee.setPhone(request.getPhone().trim());
            return toUserResponse(attendeeRepository.save(attendee));
        }

        if (user instanceof Organizer organizer) {
            if (isBlank(request.getOrganizationName()) || isBlank(request.getContactPhone())) {
                throw new BusinessException("Organization name and contact phone are required.");
            }
            organizer.setOrganizationName(request.getOrganizationName().trim());
            organizer.setContactPhone(request.getContactPhone().trim());
            return toUserResponse(organizerRepository.save(organizer));
        }

        return toUserResponse(userRepository.save(user));
    }

    private UserResponse toUserResponse(User user) {
        if (user instanceof Attendee attendee) {
            return new UserResponse(
                    attendee.getId(),
                    attendee.getName(),
                    attendee.getEmail(),
                    attendee.getRole(),
                    attendee.getUid(),
                    attendee.getPhone(),
                    null,
                    null
            );
        }
        if (user instanceof Organizer organizer) {
            return new UserResponse(
                    organizer.getId(),
                    organizer.getName(),
                    organizer.getEmail(),
                    organizer.getRole(),
                    null,
                    null,
                    organizer.getOrganizationName(),
                    organizer.getContactPhone()
            );
        }
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), null, null, null, null);
    }

    private String generateUniqueUid() {
        String candidate;
        do {
            StringBuilder sb = new StringBuilder("EH-U");
            for (int i = 0; i < 5; i++) {
                sb.append(UID_CHARS.charAt(RANDOM.nextInt(UID_CHARS.length())));
            }
            candidate = sb.toString();
        } while (attendeeRepository.existsByUid(candidate));
        return candidate;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
