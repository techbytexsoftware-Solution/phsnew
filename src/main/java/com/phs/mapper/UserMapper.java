package com.phs.mapper;

import com.phs.dto.UserDto;
import com.phs.model.User;

public class UserMapper {
    public static UserDto mapToUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setMobile(user.getMobile());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setAadharNo(user.getAadharNo());
        dto.setPanNo(user.getPanNo());
        dto.setGstNo(user.getGstNo());
        dto.setDrugLicenceNo(user.getDrugLicenceNo());
        dto.setDoctorRegistrationNo(user.getDoctorRegistrationNo());
        dto.setEmail(user.getEmail());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setCountry(user.getCountry());
        dto.setCity(user.getCity());
        dto.setPincode(user.getPincode());
        dto.setUserType(user.getUserType());
        dto.setLabRegistrationNo(user.getLabRegistrationNo());
        dto.setHospitalRegistrationNo(user.getHospitalRegistrationNo());
        dto.setPermitStatus(user.getPermitStatus());
        dto.setFoodLicense(user.getFoodLicense());
        dto.setLatitude(user.getLatitude());
        dto.setLongitude(user.getLongitude());
        return dto;
    }
}
