package com.phs.model;

import com.phs.model.enums.AddressType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String recipientName;
    private String streetAddress;
    private String city;
    private String state;
    private long postalCode;
    private String country;
    private String phoneNumber;
    private String landmark;
    private boolean isDefault;

    @Enumerated(EnumType.STRING)
    private AddressType addressType;

    @ManyToOne
    private User user;
}