package com.learning.taskapi.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learning.taskapi.dto.AuthResponse;
import com.learning.taskapi.dto.LoginRequest;
import com.learning.taskapi.dto.RegisterRequest;
import com.learning.taskapi.dto.UserResponse;
import com.learning.taskapi.exception.InvalidCredentialsException;
import com.learning.taskapi.exception.UserAlreadyExistsException;
import com.learning.taskapi.model.Role;
import com.learning.taskapi.model.User;
import com.learning.taskapi.repository.RoleRepository;
import com.learning.taskapi.repository.UserRepository;
import com.learning.taskapi.security.JwtService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new UserAlreadyExistsException(request.email());
        }

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());

        user.setPassword(
            passwordEncoder.encode(request.password())
        );

        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseThrow(() -> new java.lang.IllegalStateException("User Role not found"));

        user.setRoles(Set.of(userRole));
        User saved = userRepository.save(user);

        return new UserResponse(
            saved.getId(),
            saved.getFirstName(), 
            saved.getLastName(),
            saved.getEmail(),
            saved.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet())
        );
    }

    public AuthResponse login(LoginRequest request){
        User user = userRepository
            .findByEmail(request.email())
            .orElseThrow(InvalidCredentialsException::new);

        boolean passwordMatches =
            passwordEncoder.matches(
                request.password(),
                user.getPassword()
            );

        if(!passwordMatches){
            throw new InvalidCredentialsException();
        }

        //Obtener roles
        Set<String> roles = user.getRoles()
                            .stream()
                            .map(Role::getName)
                            .collect(Collectors.toSet());

        //Generacion token
        String token = jwtService.generateToken(user.getEmail());

        //Respuesta autenticacion
        return new AuthResponse(
            user.getId(),
            user.getEmail(),
            roles,
            token,
            "Bearer"
        );
    }
}