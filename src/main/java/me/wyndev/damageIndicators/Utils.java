package me.wyndev.damageIndicators;

import java.text.DecimalFormat;
import java.util.Map;
import java.util.TreeMap;

/**
 * Utility class with useful static methods.
 */
public class Utils {

    private static final TreeMap<Double, Character> bigNumberSuffixMap = new TreeMap<>();
    private static final DecimalFormat format = new DecimalFormat("#,###.##");
    private static final DecimalFormat bigFormat = new DecimalFormat("##0.#");

    static {
        bigNumberSuffixMap.put(1_000_000_000_000_000.0, 'Q');
        bigNumberSuffixMap.put(1_000_000_000_000.0, 'T');
        bigNumberSuffixMap.put(1_000_000_000.0, 'B');
        bigNumberSuffixMap.put(1_000_000.0, 'M');
        bigNumberSuffixMap.put(1_000.0, 'k');
    }

    /**
     * Converts a number into a string with a suffix representing the number's size.<br>
     * Example: 1,234,567 returns "1.2M".
     *
     * @param bigNumber The number to format
     * @return The suffixed string of the inputted big number
     */
    public static String formatWithBigSuffix(double bigNumber) {
        Map.Entry<Double, Character> floorEntry = bigNumberSuffixMap.floorEntry(bigNumber);
        if (floorEntry == null) return bigFormat.format(bigNumber);
        char suffix = floorEntry.getValue();
        return bigFormat.format(bigNumber / floorEntry.getKey()) + suffix;
    }

    /**
     * Formats a number with commas. <br>
     * Example: 1234567 returns "1,234,567".
     *
     * @param number The number to format
     * @return The formatted number String
     */
    public static String formatWithCommas(double number) {
        String formattedNumber = format.format(number);
        if (formattedNumber.endsWith("\\.0")) return formattedNumber.replaceAll("\\.0", "");
        return formattedNumber;
    }

    /**
     * Replaces all instances of a placeholder within a String to a given value.
     * @param text The original String to be formatted
     * @param placeholder The string of the placeholder, WITHOUT THE BRACKETS (e.g. data for {data})
     * @param value The replacement
     * @return The formatted String
     */
    public static String parsePlaceholder(String text, String placeholder, String value) {
        return text.replaceAll("\\{" + placeholder + "}", value);
    }

}
