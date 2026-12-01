package com.example.wishlist.service;

import com.example.wishlist.dto.RegisterRequest;
import com.example.wishlist.dto.UserDTO;
import com.example.wishlist.entity.User;

public interface UserService {
    UserDTO register(RegisterRequest request);

    User getByUsername(String username);

    UserDTO getCurrentUserDto(String username);
}
