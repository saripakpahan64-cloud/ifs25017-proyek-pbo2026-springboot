package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IUserRepository;
import java.util.Optional;

public class UserRepository extends InMemoryRepository<User> implements IUserRepository {
    public UserRepository() {
        super(User::getId, User::setId);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }
}
