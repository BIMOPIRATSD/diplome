package com.example.diplom.service;

import com.example.diplom.dao.UserDao;
import com.example.diplom.model.Role;
import com.example.diplom.model.User;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserDao userDao = new UserDao();

    public List<User> getAllUsers()           { return userDao.findAll(); }
    public List<User> getDrivers()            { return userDao.findByRole(Role.DRIVER); }
    public List<User> getClients()            { return userDao.findByRole(Role.CLIENT); }
    public Optional<User> findById(int id)    { return userDao.findById(id); }

    public User createUser(String username, String email, String password,
                           String firstName, String lastName, String phone, Role role) {
        if (userDao.usernameExists(username))
            throw new IllegalArgumentException("Имя пользователя уже занято");
        if (userDao.emailExists(email))
            throw new IllegalArgumentException("Email уже зарегистрирован");
        User user = new User(username, email, password, firstName, lastName, phone, role);
        return userDao.save(user);
    }

    public void updateUser(User user) {
        userDao.update(user);
    }

    public void changePassword(int userId, String oldPassword, String newPassword, String confirmPassword) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        if (!oldPassword.equals(user.getPasswordHash()))
            throw new IllegalArgumentException("Неверный текущий пароль");
        if (!newPassword.equals(confirmPassword))
            throw new IllegalArgumentException("Пароли не совпадают");
        if (newPassword.length() < 6)
            throw new IllegalArgumentException("Пароль должен содержать не менее 6 символов");
        userDao.updatePassword(userId, newPassword);
    }

    public void resetPassword(int userId, String newPassword) {
        userDao.updatePassword(userId, newPassword);
    }

    public void toggleActive(int userId) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        user.setActive(!user.isActive());
        userDao.update(user);
    }
}
