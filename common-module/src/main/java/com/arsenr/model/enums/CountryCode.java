package com.arsenr.model.enums;

import lombok.Getter;

@Getter
public enum CountryCode {
    US("United States"), UK("United Kingdom"), MX("Mexico"), CO("Colombia");

    private final String countryCodeName;

    private CountryCode(String value) {
        this.countryCodeName = value;
    }
}
