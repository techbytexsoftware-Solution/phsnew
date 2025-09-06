package com.phs.controller;

import com.phs.dto.AddressDto;
import com.phs.dto.StatusDto;
import com.phs.dto.UserDto;
import com.phs.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //http://localhost:8080/api/v1/user/get/{userType}
    @GetMapping("/get/{userType}")
    public ResponseEntity<List<UserDto>> getAllUserByType(@PathVariable String userType) {
        Set<String> validUserTypes = Set.of("seller", "hospital_lab", "buyer", "delivery_man");
        if (!validUserTypes.contains(userType.toLowerCase())) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
        List<UserDto> userDtoList = userService.getUserByRole(userType);
        if (userDtoList.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(userDtoList);
    }

    //http://localhost:8080/api/v1/user/resigter/seller
    //http://localhost:8080/api/v1/user/resigter/buyer
    //http://localhost:8080/api/v1/user/resigter/hospital
    //http://localhost:8080/api/v1/user/resigter/lab
    @PostMapping(value = {"/register/seller", "/register/buyer", "/register/hospital", "/register/lab"})
    public ResponseEntity<UserDto> registerSeller(@RequestBody UserDto userDto) {
        UserDto savedUser = userService.registerUser(userDto);
        return ResponseEntity.ok().body(savedUser);
    }

    //http://localhost:8080/api/v1/user/updateStatus
    @PutMapping("/updateStatus")
    public ResponseEntity<HttpStatus> updateStatus(@RequestBody StatusDto statusDto) {
        HttpStatus httpStatus = userService.updateUserStatus(statusDto);
        return new ResponseEntity<>(httpStatus);
    }

    //http://localhost:8080/api/v1/user/profile/{mobile}
    @GetMapping("/profile/{mobile}")
    public ResponseEntity<UserDto> getProfile(@PathVariable String mobile) {
        UserDto userDto = userService.getUser(mobile);
        return ResponseEntity.ok().body(userDto);
    }

    //http://localhost:8080/api/v1/user/add/address
    @PostMapping("/add/address")
    public ResponseEntity<AddressDto> addAddress(@RequestBody AddressDto addressDto) {
        AddressDto savedAddress = userService.addAddress(addressDto);
        return new ResponseEntity<>(savedAddress, HttpStatus.CREATED);
    }

    //http://localhost:8080/api/v1/user/getUserAddress/{userId}
    @GetMapping("/getUserAddress/{userId}")
    public ResponseEntity<List<AddressDto>> getUserAddress(@PathVariable String userId) {
        List<AddressDto> list = userService.getAddressList(userId);
        return ResponseEntity.ok().body(list);
    }
}
