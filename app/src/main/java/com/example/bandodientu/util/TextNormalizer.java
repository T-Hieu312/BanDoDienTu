package com.example.bandodientu.util;

import java.text.Normalizer;
import java.util.Locale;

public class TextNormalizer {
    public static String normalize(String input) {
        if (input == null) return "";
        String s = Normalizer.normalize(input, Normalizer.Form.NFD);
        s = s.replaceAll("\\p{InCombiningDiacriticalMarks}", "");
        s = s.replace('đ', 'd').replace('Đ', 'D');
        return s.toLowerCase(Locale.getDefault());
    }
}
