package com.shopdonutsmp.shop.util;

import java.util.HashSet;
import java.util.Set;

public final class MenuLayoutUtil {

    private MenuLayoutUtil() {
    }

    public static int normalizeSize(int size, int defaultSize) {
        if (size % 9 != 0) {
            return defaultSize;
        }
        if (size < 9 || size > 54) {
            return defaultSize;
        }
        return size;
    }

    public static Set<Integer> getDefaultBorderSlots(int size) {
        Set<Integer> slots = new HashSet<>();
        int rows = size / 9;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 9; col++) {
                if (row == 0 || row == rows - 1 || col == 0 || col == 8) {
                    slots.add(row * 9 + col);
                }
            }
        }
        return slots;
    }
}
