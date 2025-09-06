package com.phs.mapper;

import com.phs.dto.AddressDto;
import com.phs.model.Address;

public class AddressMapper {
    public static AddressDto mapToAddressDto(Address address) {
        AddressDto dto = new AddressDto();
        dto.setId(address.getId());
        dto.setRecipientName(address.getRecipientName());
        dto.setStreetAddress(address.getStreetAddress());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setPostalCode(address.getPostalCode());
        dto.setCountry(address.getCountry());
        dto.setPhoneNumber(address.getPhoneNumber());
        dto.setLandmark(address.getLandmark());
        dto.setDefault(address.isDefault());
        dto.setUserId(address.getUser().getMobile());
        dto.setAddressType(address.getAddressType());
        return dto;
    }
}
