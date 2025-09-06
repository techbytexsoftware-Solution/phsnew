package com.phs.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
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

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "mobile"),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "roleId"))
    private Set<Role> roles;
}