package dev.kumpas.module;

public enum Category {
    MAP, SIGHT, AUTO, INFO;

    public String key() {
        return "category.kumpas-client." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
