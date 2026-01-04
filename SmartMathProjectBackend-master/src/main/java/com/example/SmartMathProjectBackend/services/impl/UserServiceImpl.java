package com.example.SmartMathProjectBackend.services.impl;

import com.example.SmartMathProjectBackend.entities.Progress;
import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.VerificationCode;
import com.example.SmartMathProjectBackend.entities.dtos.LoginResponseDto;
import com.example.SmartMathProjectBackend.entities.dtos.PasswordResetDto;
import com.example.SmartMathProjectBackend.entities.dtos.VerificationCodeDto;
import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import com.example.SmartMathProjectBackend.repositories.UserProgressRepository;
import com.example.SmartMathProjectBackend.repositories.UserRepository;
import com.example.SmartMathProjectBackend.repositories.VerificationCodeRepository;
import com.example.SmartMathProjectBackend.services.UserService;
import com.example.SmartMathProjectBackend.utils.GeneralUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserProgressRepository userProgressRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailServiceImpl emailService;


    @Override
    public LoginResponseDto register(String email, String password, String firstName, String lastName) {
        boolean isSuccess = false;
        String message = "";
        String token = null;
        boolean isAdmin = false;


        if (userRepository.findByEmail(email).isPresent()) {
            message = "Email already exists";
        } else if (!GeneralUtils.isValidEmail(email)) {
            message = "Invalid email format";
        } else if (!GeneralUtils.isValidPassword(password)) {
            message = "Invalid password format";
        } else {
            token = GeneralUtils.hashMd5(email, password);
            User user = new User();
            user.setEmail(email);
            user.setToken(token);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setIsAdmin(false);
            userRepository.save(user);
            Progress progress = new Progress(user, null,
                    Difficulty.EASY, Topic.ADD_SUB,
                    0, 0, 0);
            userProgressRepository.save(progress);

            isSuccess = true;
        }

        return new LoginResponseDto(isSuccess, message, token,isAdmin);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> updateUser(User user) {
        return Optional.ofNullable(user.getId())
                .flatMap(userRepository::findById)
                .map(existingUser -> {
                    if (user.getEmail() != null) {
                        existingUser.setEmail(user.getEmail());
                    }
                    if (user.getFirstName() != null) {
                        existingUser.setFirstName(user.getFirstName());
                    }
                    if (user.getLastName() != null) {
                        existingUser.setLastName(user.getLastName());
                    }
                    return userRepository.save(existingUser);
                });
    }

    @Override
    public Optional<User> getUserByToken(String token) {
        return userRepository.findByToken(token);
    }


    @Override
    public LoginResponseDto login(String email, String password) {
        boolean isSuccess = false;
        String message = "User not exist";
        String token = null;
        boolean isAdmin = false;

        User user = userRepository.getUserByEmailAndToken(
                        email,
                        GeneralUtils.hashMd5(email, password))
                .orElse(null);

        if (user != null) {
            isSuccess = true;
            message = "";
            token = GeneralUtils.hashMd5(email, password);
            isAdmin = user.getIsAdmin();
            System.out.println("User logged in: " + email + ", isAdmin: " + isAdmin);
        }
        return new LoginResponseDto(isSuccess, message, token, isAdmin);
    }

    @PostConstruct
    @Transactional
    public void initAdminUser() {
        String adminEmail = "admin@gmail.com";
        String adminPassword = "Admin123";
        String hashedToken = GeneralUtils.hashMd5(adminEmail, adminPassword);


        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setToken(hashedToken);
            admin.setIsAdmin(true);


            userRepository.save(admin);

            System.out.println("✅ Admin user created successfully!");
        } else {
            System.out.println("ℹ️ An admin user already exists in the system.");
        }
    }

    @Override
    @Transactional
    public void initiatePasswordReset(String email) {
        verificationCodeRepository.deleteByEmail(email);

        String code = String.format("%06d", new Random().nextInt(100000, 999999));

        VerificationCode resetCode = new VerificationCode();
        resetCode.setEmail(email);
        resetCode.setCode(code);
        verificationCodeRepository.save(resetCode);

        emailService.sendVerificationCode(email, code);
    }

    @Override
    public boolean verifyResetCode(VerificationCodeDto verificationCodeDto) {
        Optional<VerificationCode> resetCode = verificationCodeRepository.findByEmailAndCode(
                verificationCodeDto.getEmail(),
                verificationCodeDto.getCode()
        );

        return resetCode.isPresent() &&
                resetCode.get().getExpirationTime().isAfter(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetDto passwordResetDto) {
        User user = userRepository.findByEmail(passwordResetDto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String hashedPassword = GeneralUtils.hashMd5(
                passwordResetDto.getEmail(),
                passwordResetDto.getNewPassword()
        );
        user.setToken(hashedPassword);
        userRepository.save(user);

        verificationCodeRepository.deleteByEmail(passwordResetDto.getEmail());
    }

    @Override
    @Transactional
    public void authorityGranting(String adminToken, Long userId, boolean isAdmin) {

        User admin = userRepository.findByToken(adminToken).orElse(null);

        if (admin != null &&admin.getIsAdmin()){
            User targetUser = userRepository.findById(userId).orElse(null);
            assert targetUser != null;
            targetUser.setIsAdmin(isAdmin);
            userRepository.save(targetUser);
        }




    }
}

