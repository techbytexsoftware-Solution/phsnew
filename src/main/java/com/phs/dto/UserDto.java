package com.phs.dto;

import lombok.*;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

    private String mobile;
    private String firstName;
    private String lastName;
    private String aadharNo;
    private String panNo;
    private String gstNo;
    private String drugLicenceNo;
    private String doctorRegistrationNo;
    private String email;
    private Date dateOfBirth;
    private String country;
    private String city;
    private String pincode;
    private String userType;
    private String labRegistrationNo;
    private String hospitalRegistrationNo;
    private String permitStatus;
    private String foodLicense;
    private Double latitude;
    private Double longitude;
}
