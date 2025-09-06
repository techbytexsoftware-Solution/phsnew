package com.phs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.phs.model.enums.AddressType;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class AddressDto {

    private long id;
    private String recipientName;
    private String streetAddress;
    private String city;
    private String state;
    private long postalCode;
    private String country;
    private String phoneNumber;
    private String landmark;
    @JsonProperty("isDefault") // Ensures JSON maps correctly
    private boolean isDefault;
    private String userId;
    private AddressType addressType;
}
