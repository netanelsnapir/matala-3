package com.example.demo.Controller;

import com.example.demo.Entity.User;
import com.example.demo.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users/")
public class UserController {

    final private UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping()
    public ResponseEntity<User> createUser(@RequestBody User user) {
        if (userService.userExists(user.getUsername())) {
            return ResponseEntity.badRequest().build();
        }
        User createdUser = userService.createUserWithDefaultRole(user.getUsername(), user.getPassword());
        return ResponseEntity.ok(createdUser);
    }

    @PostMapping("/admin")
    public ResponseEntity<User> createAdminUser(@RequestBody User user) {
        if (userService.userExists(user.getUsername())) {
            return ResponseEntity.badRequest().build();
        }
        User createdUser = userService.createAdminUser(user.getUsername(), user.getPassword());
        return ResponseEntity.ok(createdUser);
    }

    @PostMapping("/with-roles")
    public ResponseEntity<User> createUserWithRoles(
            @RequestBody User user, 
            @RequestParam Set<String> roles) {
        if (userService.userExists(user.getUsername())) {
            return ResponseEntity.badRequest().build();
        }
        User createdUser = userService.createUserWithRoles(user, roles);
        return ResponseEntity.ok(createdUser);
    }

    @GetMapping()
    public boolean checkUser(@RequestParam String username, @RequestParam String password) {
        return userService.checkUser(username, password);
    }

    @GetMapping("/getUsers")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        System.out.println("Found " + users.size() + " users");
        users.forEach(user -> System.out.println("User: " + user.getUsername()));
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{username}/roles")
    public ResponseEntity<Set<String>> getUserRoles(@PathVariable String username) {
        if (!userService.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        Set<String> roles = userService.getUserRoleNames(username);
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{username}/authorities")
    public ResponseEntity<Collection<GrantedAuthority>> getUserAuthorities(@PathVariable String username) {
        if (!userService.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        Collection<GrantedAuthority> authorities = userService.getUserAuthorities(username);
        return ResponseEntity.ok(authorities);
    }

    @GetMapping("/{username}/has-role")
    public ResponseEntity<Boolean> userHasRole(
            @PathVariable String username, 
            @RequestParam String roleName) {
        if (!userService.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        boolean hasRole = userService.userHasRole(username, roleName);
        return ResponseEntity.ok(hasRole);
    }
}