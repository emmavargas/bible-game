package com.emmanuel.biblegame.services;

import com.emmanuel.biblegame.dtos.RegisterRequest;
import com.emmanuel.biblegame.dtos.profile.PasswordUpdateRequestDto;
import com.emmanuel.biblegame.dtos.profile.ProfileData;
import com.emmanuel.biblegame.dtos.profile.ProfileUpdateRequestDto;
import com.emmanuel.biblegame.dtos.ranking.*;
import com.emmanuel.biblegame.entities.Profile;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.exceptions.EmailAlreadyExistsException;
import com.emmanuel.biblegame.exceptions.EmailNotRegisteredException;
import com.emmanuel.biblegame.exceptions.PasswordMismatchException;
import com.emmanuel.biblegame.exceptions.UserAlreadyExistsException;
import com.emmanuel.biblegame.repositories.ProfileRepository;
import com.emmanuel.biblegame.repositories.UserRepository;
import com.emmanuel.biblegame.security.JwtUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final EmailService emailService;

    public UserService(ProfileRepository profileRepository, PasswordEncoder passwordEncoder, UserRepository userRepository, JwtUtils jwtUtils, EmailService emailService) {
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
        this.emailService = emailService;
    }


    @Transactional
    public User saveUser(RegisterRequest registerRequest){
        if(userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new UserAlreadyExistsException("El usuario ya existe");
        }
        if(userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new EmailAlreadyExistsException("El correo ya existe");
        }
        if(!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new PasswordMismatchException("Las contraseñas no coinciden");
        }
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setEnable(true);
        Profile profile = new Profile();
        profile.setName(registerRequest.getName());
        profile.setLastname(registerRequest.getLastname());
        user.setProfile(profile);
        return userRepository.save(user);
    }


    @Transactional(readOnly = true)
    public ProfileData getProfileData(){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Profile profile = user.getProfile();
        return new ProfileData(
                profile.getName(),
                profile.getLastname(),
                user.getEmail(),
                user.getUsername()
        );
    }

    @Transactional
    public ProfileData updateProfileData(ProfileUpdateRequestDto profileUpdateRequestDto){
        if(userRepository.existsByUsername(profileUpdateRequestDto.username()) &&
        !profileUpdateRequestDto.username().equals(SecurityContextHolder.getContext().getAuthentication().getName())){
            throw new UserAlreadyExistsException("El usuario ya existe");
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Profile profile = user.getProfile();
        profile.setName(profileUpdateRequestDto.name());
        profile.setLastname(profileUpdateRequestDto.lastname());
        user.setUsername(profileUpdateRequestDto.username());

        user.setProfile(profile);
        userRepository.save(user);
        return new ProfileData(
                profile.getName(),
                profile.getLastname(),
                user.getEmail(),
                user.getUsername()
        );
    }

    @Transactional
    public void updatePassword(PasswordUpdateRequestDto passwordUpdateRequestDto){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        if(!passwordEncoder.matches(passwordUpdateRequestDto.currentPassword(), user.getPassword())){
            throw new PasswordMismatchException("La contraseña actual es incorrecta");
        }
        if(!passwordUpdateRequestDto.newPassword().equals(passwordUpdateRequestDto.confirmPassword())){
            throw new PasswordMismatchException("Las contraseñas no coinciden");
        }
        user.setPassword(passwordEncoder.encode(passwordUpdateRequestDto.newPassword()));
        userRepository.save(user);
    }


    @Transactional(readOnly = true)
    public void recoveryPassword(String email){
        User user = userRepository.findByEmail(email).orElseThrow(()-> new EmailNotRegisteredException("El correo no esta registrado"));
        String tokenRecovery = jwtUtils.generateTokenRecovery(user.getEmail());
        emailService.sendEmail(user.getEmail(), tokenRecovery);
    }

    @Transactional(readOnly = true)
    public boolean validateTokenRecovery(String token){
        if(!jwtUtils.validateToken(token)){
            throw new RuntimeException("Token inválido o expirado");
        }
        return true;
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword){
        if(!validateTokenRecovery(token)){
            throw new RuntimeException("Token inválido o expirado");
        }
        String email = jwtUtils.getClaims(token).getSubject();
        User user = userRepository.findByEmail(email).orElseThrow(()-> new EmailNotRegisteredException("El correo no esta registrado"));
        if(!newPassword.equals(confirmPassword)){
            throw new PasswordMismatchException("Las contraseñas no coinciden");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public void sendEmailResetPassword(String email){
        User user = userRepository.findByEmail(email).orElseThrow(()-> new EmailNotRegisteredException("El correo no esta registrado"));
        String tokenRecovery = jwtUtils.generateTokenRecovery(user.getEmail());
        emailService.sendEmail(user.getEmail(), tokenRecovery);
    }
}
