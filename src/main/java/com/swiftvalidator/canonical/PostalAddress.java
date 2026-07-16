package com.swiftvalidator.canonical;

import java.util.List;

public record PostalAddress(
        List<String> addressLines,
        String streetName,
        String buildingNumber,
        String townName,
        String postalCode,
        String country
) {
}
