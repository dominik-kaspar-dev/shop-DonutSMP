package com.shopdonutsmp.shop.config.model;

public final class MenuConfig {

    private final String title;
    private final int size;
    private final MenuBorder border;

    public MenuConfig(String title, int size, MenuBorder border) {
        this.title = title;
        this.size = size;
        this.border = border;
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public MenuBorder getBorder() {
        return border;
    }
}
