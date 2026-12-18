package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.PasswordHasher;
import org.delcom.ifs25017springbootkopicraft.domain.Validation;
import org.delcom.ifs25017springbootkopicraft.domain.entity.Role;
import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IUserRepository;
import java.time.LocalDateTime;

public class AuthUseCase {
    private static final int MIN_PASSWORD = 4;
    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String name, String password) {
        String u = Validation.requireText("Username", username).toLowerCase();
        String n = Validation.requireText("Nama", name);
        requirePassword(password);
        if (users.findByUsername(u).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return users.save(new User(null, u, n, PasswordHasher.hash(password), Role.USER, null,
                LocalDateTime.now()));
    }

    public User login(String username, String password) {
        String u = username == null ? "" : username.trim().toLowerCase();
        User user = users.findByUsername(u)
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
        if (!PasswordHasher.matches(password, user.getPasswordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    /** Membuat admin dari ROOT_* bila belum ada. Mengembalikan true bila admin baru dibuat. */
    public boolean seedRoot(String username, String password) {
        String u = Validation.requireText("ROOT_USERNAME", username).toLowerCase();
        var existing = users.findByUsername(u);
        if (existing.isPresent()) {
            User admin = existing.get();
            // Samakan password admin dengan ROOT_PASSWORD agar akun uji selalu bisa login.
            if (admin.isAdmin() && password != null && !PasswordHasher.matches(password, admin.getPasswordHash())) {
                admin.setPasswordHash(PasswordHasher.hash(password));
                users.save(admin);
            }
            return false;
        }
        users.save(new User(null, u, "Administrator", PasswordHasher.hash(password), Role.ADMIN, null,
                LocalDateTime.now()));
        return true;
    }

    static void requirePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
    }
}
