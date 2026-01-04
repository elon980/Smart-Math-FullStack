package com.example.SmartMathProjectBackend.controllers;

import com.example.SmartMathProjectBackend.entities.User;
import com.example.SmartMathProjectBackend.entities.UserBehavior;
import com.example.SmartMathProjectBackend.entities.dtos.LoginResponseDto;
import com.example.SmartMathProjectBackend.entities.dtos.PasswordResetDto;
import com.example.SmartMathProjectBackend.entities.dtos.UserDto;
import com.example.SmartMathProjectBackend.entities.dtos.VerificationCodeDto;
import com.example.SmartMathProjectBackend.repositories.UserBehaviorRepository;
import com.example.SmartMathProjectBackend.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin("*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final UserBehaviorRepository userBehaviorRepository;


    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody UserDto userDto) {
        return userService.login(userDto.getEmail(), userDto.getPassword());

    }

    @PostMapping("/register")
    public LoginResponseDto register(@RequestBody UserDto userDto) {
        System.out.println("email: " + userDto.getEmail());
        return userService.register(userDto.getEmail(), userDto.getPassword(), userDto.getFirstName(), userDto.getLastName());
    }

    @PostMapping("/update-profile")
    public ResponseEntity<User> updateUser(@RequestBody User user) {
        return userService.updateUser(user)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }

    @GetMapping("/info")
    public ResponseEntity<UserDto> getUserByToken(@RequestParam String token) {
        Optional<User> user = userService.getUserByToken(token);
        if (user.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        UserDto userInfo = new UserDto();
        userInfo.setEmail(user.get().getEmail());
        userInfo.setFirstName(user.get().getFirstName());
        userInfo.setLastName(user.get().getLastName());
        userInfo.setId(user.get().getId());
        return new ResponseEntity<>(userInfo, HttpStatus.OK);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        userService.initiatePasswordReset(email);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/code-verification")
    public ResponseEntity<?> codeVerification(@RequestBody VerificationCodeDto verificationCodeDto) {
        boolean isValid = userService.verifyResetCode(verificationCodeDto);
        return ResponseEntity.ok(isValid);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody PasswordResetDto passwordResetDto){
        userService.resetPassword(passwordResetDto);
        return ResponseEntity.ok().build();

    }
    @GetMapping("/behavior")
    public UserBehavior getUserBehavior(@RequestParam String token) {

        UserBehavior behavior = userBehaviorRepository.findByUserId(1L).orElse(new UserBehavior());
        return behavior;
    }

}
