package com.risencore.risencore_api.service;

import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.ChangePasswordRequestDTO;
import com.risencore.risencore_api.dto.UserDTO;
import com.risencore.risencore_api.dto.UserDataExportDTO;
import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();

    void changePassword(ChangePasswordRequestDTO request);

    UserDataExportDTO exportCurrentUserData();

    void deleteCurrentUserAccount();

    void promoteUserToAdmin(String username);

    void demoteUserFromAdmin(String username);

    void deleteUser(Long userId);

    User getCurrentUser();
}
