package com.example.diplom.controller;

import com.example.diplom.model.User;

public interface TabController {
    void setCurrentUser(User user);
    void refresh();
}
