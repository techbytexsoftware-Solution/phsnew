package com.phs.service.impl;

import com.phs.dto.AddressDto;
import com.phs.dto.StatusDto;
import com.phs.dto.UserDto;
import com.phs.exception.APIException;
import com.phs.exception.ResourceNotFoundException;
import com.phs.mapper.AddressMapper;
import com.phs.mapper.UserMapper;
import com.phs.model.Address;
import com.phs.model.Role;
import com.phs.model.User;
import com.phs.repository.AddressRepository;
import com.phs.repository.RoleRepository;
import com.phs.repository.UserRepository;
import com.phs.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, AddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    public List<UserDto> getUserByRole(String roleType) {
        List<User> userList = userRepository.findAllByUserType(roleType);
        return userList.stream()
                .map(UserMapper::mapToUserDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto registerUser(UserDto userDto) {
        if (userRepository.existsById(userDto.getMobile())) {
            throw new APIException(HttpStatus.BAD_REQUEST, "User already exists.");
        }
        userDto.setPermitStatus("PENDING");
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("ROLE_" + userDto.getUserType());
        if (userRole == null) {
            throw new ResourceNotFoundException(String.format("Default role 'ROLE_%s' not found", userDto.getUserType()));
        }
        roles.add(userRole);

        User user = new User();
        user.setRoles(roles);
        user.setMobile(userDto.getMobile());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setAadharNo(userDto.getAadharNo());
        user.setPanNo(userDto.getPanNo());
        user.setGstNo(userDto.getGstNo());
        user.setDrugLicenceNo(userDto.getDrugLicenceNo());
        user.setDoctorRegistrationNo(userDto.getDoctorRegistrationNo());
        user.setEmail(userDto.getEmail());
        user.setDateOfBirth(userDto.getDateOfBirth());
        user.setCountry(userDto.getCountry());
        user.setCity(userDto.getCity());
        user.setPincode(userDto.getPincode());
        user.setUserType(userDto.getUserType().toUpperCase());
        user.setLabRegistrationNo(userDto.getLabRegistrationNo());
        user.setHospitalRegistrationNo(userDto.getHospitalRegistrationNo());
        user.setPermitStatus(userDto.getPermitStatus());
        user.setFoodLicense(userDto.getFoodLicense());
        user.setLatitude(userDto.getLatitude());
        user.setLongitude(userDto.getLongitude());
        User savedUser = userRepository.save(user);
        return UserMapper.mapToUserDto(savedUser);
    }

    @Override
    public HttpStatus updateUserStatus(StatusDto statusDto) {
        User user = userRepository.findById(statusDto.getMobile()).orElseThrow(() ->
                new ResourceNotFoundException("User not found."));
        user.setPermitStatus(statusDto.getStatus());
        User updatedUser = userRepository.save(user);
        if (statusDto.getStatus().equalsIgnoreCase(updatedUser.getPermitStatus())) {
            return HttpStatus.OK;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    public UserDto getUser(String userMobile) {
        User user = userRepository.findById(userMobile).orElseThrow(() ->
                new ResourceNotFoundException("User Not Found"));
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public AddressDto addAddress(AddressDto addressDto) {
        User user = userRepository.findById(addressDto.getUserId()).orElseThrow(
                () -> new ResourceNotFoundException("User Not Found"));
        Address address = new Address();
        address.setUser(user);
        address.setStreetAddress(addressDto.getStreetAddress());
        address.setCity(addressDto.getCity());
        address.setCountry(addressDto.getCountry());
        address.setPostalCode(addressDto.getPostalCode());
        address.setRecipientName(addressDto.getRecipientName());
        address.setLandmark(addressDto.getLandmark());
        address.setPhoneNumber(addressDto.getPhoneNumber());
        address.setState(addressDto.getState());
        address.setAddressType(addressDto.getAddressType());
        address.setDefault(addressDto.isDefault());
        Address savedAddress = addressRepository.save(address);
        return AddressMapper.mapToAddressDto(savedAddress);
    }

    @Override
    public List<AddressDto> getAddressList(String userId) {
        List<Address> addresses = addressRepository.findByUserMobile(userId);
        if (addresses.isEmpty()) {
            throw new APIException(HttpStatus.NO_CONTENT, "No address available, add address to continue shopping.");
        }
        return addresses.stream()
                .map(AddressMapper::mapToAddressDto)
                .collect(Collectors.toList());
    }
}
