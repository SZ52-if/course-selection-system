package com.course.service;

import com.course.model.User;
import com.course.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(password)) {
            throw new RuntimeException("用户名或密码错误");
        }
        return userOpt.get();
    }

    public List<User> listAll() {
        return userRepository.findAll();
    }

    public List<User> listByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User create(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (user.getMaxCredits() == null) {
            user.setMaxCredits(30);
        }
        return userRepository.save(user);
    }

    public User update(Long id, User updated) {
        User existing = getById(id);
        if (!existing.getUsername().equals(updated.getUsername())
                && userRepository.existsByUsername(updated.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        existing.setUsername(updated.getUsername());
        existing.setName(updated.getName());
        existing.setDepartment(updated.getDepartment());
        existing.setMaxCredits(updated.getMaxCredits());
        if (updated.getPassword() != null && !updated.getPassword().isEmpty()) {
            existing.setPassword(updated.getPassword());
        }
        return userRepository.save(existing);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(newPassword);
        userRepository.save(user);
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("用户不存在");
        }
        userRepository.deleteById(id);
    }
}
