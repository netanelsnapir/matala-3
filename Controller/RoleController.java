package com.example.demo.Controller;

import com.example.demo.Entity.Role;
import com.example.demo.Service.RoleService;
import com.example.demo.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;
    private final UserService userService;

    @Autowired
    public RoleController(RoleService roleService, UserService userService) {
        this.roleService = roleService;
        this.userService = userService;
    }

    @GetMapping
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    @PostMapping
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        if (roleService.roleExists(role.getRoleName())) {
            return ResponseEntity.badRequest().build();
        }
        Role createdRole = roleService.createRole(role);
        return ResponseEntity.ok(createdRole);
    }

    @PostMapping("/{roleName}")
    public ResponseEntity<Role> createRoleByName(@PathVariable String roleName) {
        if (roleService.roleExists(roleName)) {
            return ResponseEntity.badRequest().build();
        }
        Role createdRole = roleService.createRoleByName(roleName);
        return ResponseEntity.ok(createdRole);
    }

    @PostMapping("/assign")
    public ResponseEntity<String> assignRoleToUser(
            @RequestParam String username, 
            @RequestParam String roleName) {
        
        if (!userService.userExists(username)) {
            return ResponseEntity.badRequest().body("User not found");
        }
        
        if (!roleService.roleExists(roleName)) {
            return ResponseEntity.badRequest().body("Role not found");
        }
        
        userService.addRoleToUser(username, roleName);
        return ResponseEntity.ok("Role assigned successfully");
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> removeRoleFromUser(
            @RequestParam String username, 
            @RequestParam String roleName) {
        
        if (!userService.userExists(username)) {
            return ResponseEntity.badRequest().body("User not found");
        }
        
        userService.removeRoleFromUser(username, roleName);
        return ResponseEntity.ok("Role removed successfully");
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<Set<String>> getUserRoles(@PathVariable String username) {
        if (!userService.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        
        Set<String> roles = userService.getUserRoleNames(username);
        return ResponseEntity.ok(roles);
    }
}