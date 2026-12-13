package com.dao;

import java.util.List;

import com.dto.UserDTO;

public interface UserDAO {

    String ADMIN_EMAIL = "admin@gmail.com";

    int registerUser(UserDTO user);

    boolean isEmailExists(String email);

    boolean isEmailUsedByOther(String email, int userId);

    UserDTO login(String email, String password);

    UserDTO getUserById(int userId);

    List<UserDTO> getAllCustomers();

    List<UserDTO> searchCustomers(String keyword);

    int updateProfile(int userId, String name, String email);

    int updatePassword(int userId, String newPassword);

    int deleteUser(int userId);
}