package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserService userService, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Role adminRole = createRoleIfNotExists("ROLE_ADMIN");
        Role userRole = createRoleIfNotExists("ROLE_USER");

        createUserIfNotExists("admin@mail.ru", "Admin", "Admin", 35, "admin", Set.of(adminRole, userRole));
        createUserIfNotExists("user@mail.ru", "User", "User", 30, "user", Set.of(userRole));
    }

    private Role createRoleIfNotExists(String roleName) {
        return roleService.getRoleByName(roleName)
                .orElseGet(() -> {
                    Role role = new Role(roleName);
                    roleService.save(role);
                    return role;
                });
    }

    private void createUserIfNotExists(String email, String firstName, String lastName, Integer age, String password, Set<Role> roles) {
        try {
            userService.findUserByEmail(email);
        } catch (Exception e) {
            User user = new User();
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setAge(age);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRoles(new HashSet<>(roles));

            userService.createUser(user);
        }
    }
}