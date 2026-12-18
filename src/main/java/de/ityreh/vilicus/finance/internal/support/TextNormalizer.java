package de.ityreh.vilicus.finance.internal.support;

import java.util.Locale;

/** Normalizes free-text counterparties so grouping and matching are stable. */
public final class TextNormalizer {

    private TextNormalizer() {
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
