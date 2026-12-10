package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.PasswordHasher;
import org.delcom.ifs25017springbootkopicraft.domain.Validation;
import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.domain.exception.EntityNotFoundException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IUserRepository;
import java.util.Comparator;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public User get(Integer id) {
        Validation.requireId("pengguna", id);
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    public List<User> list() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(User::getUsername)).toList();
    }

    /** Ubah nama, password (opsional bila kosong), dan foto (opsional bila null). */
    public User updateProfile(Integer id, String name, String newPassword, String photoPath) {
        User user = get(id);
        user.setName(Validation.requireText("Nama", name));
        if (newPassword != null && !newPassword.isEmpty()) {
            AuthUseCase.requirePassword(newPassword);
            user.setPasswordHash(PasswordHasher.hash(newPassword));
        }
        if (photoPath != null) {
            user.setPhotoPath(photoPath);
        }
        return users.save(user);
    }
}
