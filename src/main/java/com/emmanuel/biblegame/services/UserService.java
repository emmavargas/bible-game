package com.emmanuel.biblegame.services;

import com.emmanuel.biblegame.dtos.RegisterRequest;
import com.emmanuel.biblegame.entities.Profile;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.exceptions.EmailAlreadyExistsException;
import com.emmanuel.biblegame.exceptions.PasswordMismatchException;
import com.emmanuel.biblegame.exceptions.UserAlreadyExistsException;
import com.emmanuel.biblegame.repositories.ProfileRepository;
import com.emmanuel.biblegame.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(ProfileRepository profileRepository, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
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
}
