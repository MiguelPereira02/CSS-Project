package pt.ul.fc.css.tascaeats.utils;

import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

/**
 * Utility class for parsing common data types from string representations.
 */
public class ParsingUtils {

    private ParsingUtils() {
        // Utility class - no instances
    }

    /**
     * Parses an ID from a string that contains "id=<value>" format.
     * Format: "id=123|..." returns 123
     *
     * @param str the string to parse
     * @return the parsed ID, or -1 if parsing fails
     */
    public static long parseId(String str) {
        try {
            if (str == null || str.trim().isEmpty()) {
                return -1;
            }
            var parts = str.split("\\|");
            var idPart = parts[0].trim();
            return Long.parseLong(idPart.substring(idPart.indexOf('=') + 1));
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Parses an OrderStatus from a string containing "state=<STATUS_NAME>" format.
     *
     * @param str the string to parse
     * @return the parsed OrderStatus, or CREATED if parsing fails
     */
    public static OrderStatus parseOrderState(String str) {
        try {
            if (str == null || str.isEmpty()) {
                return OrderStatus.CREATED;
            }
            int index = str.lastIndexOf("state=");
            if (index < 0) {
                return OrderStatus.CREATED;
            }
            String statusStr = str.substring(index + 6).trim();
            return OrderStatus.valueOf(statusStr);
        } catch (Exception e) {
            return OrderStatus.CREATED;
        }
    }

    /**
     * Parses a float value from a string.
     *
     * @param str the string to parse
     * @return the parsed float value, or 0.0f if parsing fails
     */
    public static float parseFloat(String str) {
        try {
            if (str == null || str.trim().isEmpty()) {
                return 0.0f;
            }
            return Float.parseFloat(str.trim());
        } catch (Exception e) {
            return 0.0f;
        }
    }

    /**
     * Parses a long value from a string.
     *
     * @param str the string to parse
     * @return the parsed long value, or 0L if parsing fails
     */
    public static long parseLong(String str) {
        try {
            if (str == null || str.trim().isEmpty()) {
                return 0L;
            }
            return Long.parseLong(str.trim());
        } catch (Exception e) {
            return 0L;
        }
    }
}
