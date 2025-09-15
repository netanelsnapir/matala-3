package com.example.demo.Config;

import com.example.demo.Entity.Role;
import com.example.demo.Entity.User;
import com.example.demo.Service.RoleService;
import com.example.demo.Service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.Set;

@Component
public class DatabaseStartupValidator implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseStartupValidator.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleService roleService;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        logger.info("Starting database validation and initialization...");

        try {
            // Check if user table exists by trying to query it
            entityManager.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
            logger.info("User table exists and is accessible.");
            
            // Check if role table exists
            entityManager.createQuery("SELECT COUNT(r) FROM Role r", Long.class).getSingleResult();
            logger.info("Role table exists and is accessible.");

            // Step 1: Create default roles if they don't exist
            createDefaultRoles();

            // Step 2: Create initial admin user if none exists
            createInitialAdminUser();
            
            // Step 3: Create additional default users for testing
            createDefaultTestUsers();

        } catch (Exception e) {
            logger.error("Error during database validation: ", e);
            // The application will continue to run, but log the error
            // JPA with ddl-auto=update should handle table creation automatically
        }

        logger.info("Database validation and initialization completed.");
    }
    
    /**
     * Creates default roles required by the application
     */
    private void createDefaultRoles() {
        logger.info("Creating default roles...");
        
        String[] defaultRoles = {"ADMIN", "USER", "MODERATOR", "EDITOR"};
        
        for (String roleName : defaultRoles) {
            if (!roleService.roleExists(roleName)) {
                roleService.createRoleByName(roleName);
                logger.info("Created default role: {}", roleName);
            } else {
                logger.debug("Role already exists: {}", roleName);
            }
        }
        
        logger.info("Default roles creation completed.");
    }
    
    /**
     * Creates the initial admin user with full privileges
     */
    private void createInitialAdminUser() {
        logger.info("Creating initial admin user...");
        
        String adminUsername = "admin";
        String adminPassword = "admin123";
        
        if (!userService.userExists(adminUsername)) {
            // Create admin user with ADMIN and USER roles
            User adminUser = userService.createUserWithRoles(
                new User(adminUsername, adminPassword), 
                Set.of("ADMIN", "USER")
            );
            
            logger.info("Created initial admin user: {} with roles: {}", 
                adminUsername, userService.getUserRoleNames(adminUsername));
            
            // Verify the admin user was created properly
            User createdAdmin = userService.findByUsernameWithRoles(adminUsername);
            if (createdAdmin != null && !createdAdmin.getRoles().isEmpty()) {
                logger.info("Admin user verification successful. User has {} roles.", 
                    createdAdmin.getRoles().size());
            } else {
                logger.warn("Admin user verification failed. User may not have roles assigned properly.");
            }
        } else {
            logger.info("Admin user already exists: {}", adminUsername);
            // Check if admin has proper roles
            Set<String> adminRoles = userService.getUserRoleNames(adminUsername);
            logger.info("Existing admin user roles: {}", adminRoles);
            
            // Ensure admin has ADMIN role
            if (!adminRoles.contains("ADMIN")) {
                userService.addRoleToUser(adminUsername, "ADMIN");
                logger.info("Added ADMIN role to existing admin user.");
            }
        }
    }
    
    /**
     * Creates additional default users for testing purposes
     */
    private void createDefaultTestUsers() {
        logger.info("Creating default test users...");
        
        // Create a regular user
        String regularUsername = "user";
        String regularPassword = "user123";
        
        if (!userService.userExists(regularUsername)) {
            User regularUser = userService.createUserWithRoles(
                new User(regularUsername, regularPassword), 
                Set.of("USER")
            );
            logger.info("Created regular user: {} with roles: {}", 
                regularUsername, userService.getUserRoleNames(regularUsername));
        }
        
        // Create a moderator user
        String moderatorUsername = "moderator";
        String moderatorPassword = "mod123";
        
        if (!userService.userExists(moderatorUsername)) {
            User moderatorUser = userService.createUserWithRoles(
                new User(moderatorUsername, moderatorPassword), 
                Set.of("MODERATOR", "USER")
            );
            logger.info("Created moderator user: {} with roles: {}", 
                moderatorUsername, userService.getUserRoleNames(moderatorUsername));
        }
        
        logger.info("Default test users creation completed.");
    }
}