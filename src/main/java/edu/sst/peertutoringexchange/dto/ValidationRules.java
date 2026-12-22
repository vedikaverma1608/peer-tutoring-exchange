package edu.sst.peertutoringexchange.dto;

/** Validation patterns shared by the request DTOs, so each rule is written once. */
public final class ValidationRules {

    /** At least one non-whitespace character; (?s) allows multi-line text. */
    public static final String NOT_BLANK = "(?s).*\\S.*";

    /** Requires a dot in the domain, which @Email alone does not. */
    public static final String EMAIL = ".+@.+\\..+";

    /**
     * English letters, digits, spaces and + # . _ - with at least one letter or digit.
     * This stops MySQL treating accented and unaccented spellings as the same tag.
     */
    public static final String TAG = "[A-Za-z0-9+#._ -]*[A-Za-z0-9][A-Za-z0-9+#._ -]*";

    public static final String TAG_MESSAGE =
            "Tags may use letters, digits, spaces and + # . _ - only";

    private ValidationRules() {
    }
}
