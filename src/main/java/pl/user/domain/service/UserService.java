package pl.user.domain.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import pl.core.security.SecuredRoles;
import pl.user.persistence.entity.UserEntity;
import pl.user.persistence.enumeration.UserRole;
import pl.user.persistence.id.UserId;
import pl.user.persistence.repository.UserRepository;

@ApplicationScoped
public class UserService {

    @Inject
    private UserRepository repository;

    public Optional<UserEntity> findUser(UserId id) {
        return repository.findById(id);
    }

    public List<UserEntity> findAllUsers() {
        return repository.findAll();
    }

    public Optional<UserEntity> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    public void registerNewUser(String username, String rawPassword, String email) {
        // Wersja 2A ($2a$) zapewnia pełną zgodność z BCryptPasswordEncoder w Spring Security
        String passwordHash = BCrypt.with(BCrypt.Version.VERSION_2A)
                .hashToString(12, rawPassword.toCharArray());

        UserEntity newUser = UserEntity.builder()
                .id(UserId.of(UUID.randomUUID()))
                .username(username)
                .passwordHash(passwordHash)
                .email(email)
                .role(UserRole.USER)
                .build();

        repository.save(newUser);
    }

    @SecuredRoles({"ADMIN", "USER"})
    public List<String> findAllUsernames() {
        return repository.findAllUsernames();
    }
}
