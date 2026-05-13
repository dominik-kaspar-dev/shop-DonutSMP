package com.shopdonutsmp.shop.currency;

public enum CurrencyType {
    VAULT("Vault"),
    PLAYERPOINTS("PlayerPoints");

    private final String displayName;

    CurrencyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static CurrencyType fromString(String value) {
        if (value == null) {
            return null;
        }
        for (CurrencyType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
