package com.example.SmartMathProjectBackend.services;

import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.dtos.LoginResponseDto;
import com.example.SmartMathProjectBackend.entities.dtos.PasswordResetDto;
import com.example.SmartMathProjectBackend.entities.dtos.VerificationCodeDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UserService {

     LoginResponseDto login(String email, String password);
     LoginResponseDto register(String email, String password, String firstName, String lastName);
     List<User> getAllUsers();
     Optional<User> updateUser(User user);
     Optional<User> getUserByToken(String token);
     void initiatePasswordReset(String email);
     boolean verifyResetCode(VerificationCodeDto verificationCodeDto);
     void resetPassword(PasswordResetDto passwordResetDto);
     void authorityGranting(String adminToken, Long userId, boolean isAdmin);
}
