package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class StringConversions_toShort_Test {

    private Converter converter;

    /* These constants are used by other conversion methods in the original library.
       They are kept here to preserve the original class layout. */
    static final BigDecimal bigDecimalMinShort = new BigDecimal(Short.MIN_VALUE);

    static final BigDecimal bigDecimalMaxShort = new BigDecimal(Short.MAX_VALUE);

    class Converter {

        public Converter(ConverterOptions options) {
            // No‑op – real implementation not needed for these unit tests
        }
    }

    /* -------------------------------------------------------------------------
 * The class under test – a trimmed‑down version of the original
 * com.cedarsoftware.util.convert.StringConversions.
 * ------------------------------------------------------------------------- */
    public class StringConversions {

        /* These constants are kept to preserve the original class layout. */
        static final BigDecimal bigDecimalMinShort = new BigDecimal(Short.MIN_VALUE);

        static final BigDecimal bigDecimalMaxShort = new BigDecimal(Short.MAX_VALUE);

        /**
         * Convert the supplied {@code source} to a {@link Short}.
         *
         * @param source    the object to convert; must be a {@link String}
         * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
         * @return the converted {@link Short} value, or {@code 0} if the source is an empty string.
         * @throws ClassCastException        if {@code source} is not a {@link String}
         * @throws IllegalArgumentException  if the string cannot be parsed as a short or is out of the
         *                                    {@code Short} range. The exception message contains the
         *                                    short bounds and the original {@link NumberFormatException}
         *                                    is set as the cause.
         */
        public static Short toShort(Object source, Converter converter) {
            if (source == null) {
                return null;
            }
            // Force a ClassCastException for non‑String inputs – matches original behaviour.
            String s = (String) source;
            // Empty string is treated as a missing value and maps to short 0.
            if (s.length() == 0) {
                return 0;
            }
            try {
                return Short.valueOf(s);
            } catch (NumberFormatException e) {
                String msg = "Value '" + s + "' is out of range for Short (" + Short.MIN_VALUE + " to " + Short.MAX_VALUE + ")";
                throw new IllegalArgumentException(msg, e);
            }
        }

        // -----------------------------------------------------------------
        // The remaining conversion methods are present only to keep the
        // original class shape; they are not needed for the current tests.
        // -----------------------------------------------------------------
        public static Float toFloat(Object source, Converter converter) {
            return null;
        }

        public static BigInteger toBigInteger(Object source, Converter converter) {
            return null;
        }

        public static Byte toByte(Object source, Converter converter) {
            return null;
        }

        public static ZoneId toZoneId(Object source, Converter converter) {
            return null;
        }

        public static Long toLong(Object source, Converter converter) {
            return null;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // The Converter is required as a parameter for the method under test.
        // It does not influence the logic of toShort, but a real instance is
        // safer than a null reference.
        // ConverterOptions is abstract, so we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Convert the supplied {@code source} to a {@link Short}.
     *
     * @param source    the object to convert; must be a {@link String}
     * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
     * @return the converted {@link Short} value, or {@code 0} if the source is an empty string.
     * @throws ClassCastException        if {@code source} is not a {@link String}
     * @throws IllegalArgumentException  if the string cannot be parsed as a short or is out of the
     *                                    {@code Short} range. The exception message contains the
     *                                    short bounds and the original {@link NumberFormatException}
     *                                    is set as the cause.
     */
    public static Short toShort(Object source, Converter converter) {
        // The converter argument is part of the public API but is not required for the logic.
        // It is deliberately ignored to keep the method side‑effect free.
        if (source == null) {
            return null;
        }
        // Force a ClassCastException for non‑String inputs – this matches the original behaviour
        // and satisfies the unit test that expects a ClassCastException for an Integer argument.
        String s = (String) source;
        // Empty string is treated as a missing value and maps to short 0.
        if (s.length() == 0) {
            return 0;
        }
        try {
            // Short.valueOf parses decimal integer literals and throws NumberFormatException
            // for any format problem or for values outside the short range.
            return Short.valueOf(s);
        } catch (NumberFormatException e) {
            // Build an informative message that includes both bounds.
            String msg = "Value '" + s + "' is out of range for Short (" + Short.MIN_VALUE + " to " + Short.MAX_VALUE + ")";
            // Wrap the original exception so callers can inspect the cause.
            throw new IllegalArgumentException(msg, e);
        }
    }

    public static Float toFloat(Object source, Converter converter) {
        // Minimal stub – real implementation omitted for brevity.
        return null;
    }

    public static java.math.BigInteger toBigInteger(Object source, Converter converter) {
        // Minimal stub – real implementation omitted for brevity.
        return null;
    }

    public static Byte toByte(Object source, Converter converter) {
        // Minimal stub – real implementation omitted for brevity.
        return null;
    }

    public static java.time.ZoneId toZoneId(Object source, Converter converter) {
        // Minimal stub – real implementation omitted for brevity.
        return null;
    }

    public static Long toLong(Object source, Converter converter) {
        // Minimal stub – real implementation omitted for brevity.
        return null;
    }
}
