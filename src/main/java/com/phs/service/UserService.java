package com.phs.service;

import com.phs.dto.AddressDto;
import com.phs.dto.StatusDto;
import com.phs.dto.UserDto;
import com.phs.model.User;
import org.springframework.http.HttpStatus;

import java.util.List;

public interface UserService {
    List<UserDto> getUserByRole(String roleType);
    UserDto registerUser(UserDto userDto);
    HttpStatus updateUserStatus(StatusDto statusDto);
    UserDto getUser(String userMobile);
    AddressDto addAddress(AddressDto addressDto);
    List<AddressDto> getAddressList(String userId);
}