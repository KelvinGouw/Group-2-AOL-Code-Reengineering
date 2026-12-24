package com.binus.legacystore;

public record Address(String street, String city, String postalCode, String country) {
    public String shippingLines() {
        return "  " + street + "\n  " + city + ", " + postalCode + "\n  " + country + "\n";
    }
}
