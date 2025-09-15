package com.example.demo.Service;

import com.example.demo.Entity.Role;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, RoleService roleService) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User createUser(User user) {
        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        return userRepository.save(user);
    }
    
    public User createUserWithRoles(User user, Set<String> roleNames) {
        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        
        // Add roles to user
        if (roleNames != null && !roleNames.isEmpty()) {
            for (String roleName : roleNames) {
                Optional<Role> roleOpt = roleService.findByRoleName(roleName);
                if (roleOpt.isPresent()) {
                    user.addRole(roleOpt.get());
                } else {
                    // Create role if it doesn't exist
                    Role newRole = roleService.createRoleByName(roleName);
                    user.addRole(newRole);
                }
            }
        }
        
        return userRepository.save(user);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
    
    /**
     * Retrieves user with roles eagerly loaded for authentication purposes
     */
    public User findByUsernameWithRoles(String username) {
        return userRepository.findByUsernameWithRoles(username).orElse(null);
    }

    /**
     * Converts user roles to GrantedAuthority with ROLE_ prefix
     */
    public Collection<GrantedAuthority> getUserAuthorities(User user) {
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName()))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets user authorities by username
     */
    public Collection<GrantedAuthority> getUserAuthorities(String username) {
        User user = findByUsernameWithRoles(username);
        if (user == null) {
            return Set.of();
        }
        return getUserAuthorities(user);
    }

    public boolean checkUser(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return false;
        }
        User user = userOpt.get();
        // Use BCrypt to check the password against the hashed version
        return passwordEncoder.matches(password, user.getPassword());
    }

    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public User addRoleToUser(String username, String roleName) {
        Optional<User> userOpt = userRepository.findByUsernameWithRoles(username);
        Optional<Role> roleOpt = roleService.findByRoleName(roleName);
        
        if (userOpt.isPresent() && roleOpt.isPresent()) {
            User user = userOpt.get();
            Role role = roleOpt.get();
            user.addRole(role);
            return userRepository.save(user);
        }
        return null;
    }
    
    public User removeRoleFromUser(String username, String roleName) {
        Optional<User> userOpt = userRepository.findByUsernameWithRoles(username);
        Optional<Role> roleOpt = roleService.findByRoleName(roleName);
        
        if (userOpt.isPresent() && roleOpt.isPresent()) {
            User user = userOpt.get();
            Role role = roleOpt.get();
            user.removeRole(role);
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * Checks if user has a specific role
     */
    public boolean userHasRole(String username, String roleName) {
        User user = findByUsernameWithRoles(username);
        if (user == null) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals(roleName));
    }
    
    /**
     * Gets all role names for a user
     */
    public Set<String> getUserRoleNames(String username) {
        User user = findByUsernameWithRoles(username);
        if (user == null) {
            return Set.of();
        }
        return user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());
    }
    
    /**
     * Creates a user with default USER role if no roles specified
     */
    public User createUserWithDefaultRole(String username, String password) {
        User user = new User(username, password);
        return createUserWithRoles(user, Set.of("USER"));
    }
    
    /**
     * Creates an admin user with both ADMIN and USER roles
     */
    public User createAdminUser(String username, String password) {
        User user = new User(username, password);
        return createUserWithRoles(user, Set.of("ADMIN", "USER"));
    }
}