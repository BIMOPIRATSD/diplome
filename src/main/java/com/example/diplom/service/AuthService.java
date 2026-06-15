package com.example.diplom.service;

import com.example.diplom.dao.UserDao;
import com.example.diplom.model.User;
import com.example.diplom.util.SessionManager;

import java.util.Optional;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) {
        Optional<User> opt = userDao.findByUsername(username);
        if (opt.isEmpty()) throw new IllegalArgumentException("Пользователь не найден");
        User user = opt.get();
        if (!user.isActive()) throw new IllegalStateException("Аккаунт заблокирован");
        if (!password.equals(user.getPasswordHash()))
            throw new IllegalArgumentException("Неверный пароль");
        SessionManager.getInstance().login(user);
        return user;
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }

    public String hashPassword(String plain) {
        return plain;
    }

    public boolean checkPassword(String plain, String hash) {
        return plain.equals(hash);
    }
}
