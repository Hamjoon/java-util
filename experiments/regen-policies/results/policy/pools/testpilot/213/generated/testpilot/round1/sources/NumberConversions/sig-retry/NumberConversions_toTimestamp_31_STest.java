package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_STest {

    /**
     * Simple {@link Converter} implementation that can turn a numeric {@link String}
     * into a {@link Long}.  This is sufficient for the purposes of this test.
     */
    private static final Converter SIMPLE_STRING_TO_LONG_CONVERTER = new Converter() {
        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> targetClass) {
            if (source instanceof String && targetClass == Long.class) {
                return (T) Long.valueOf((String) source);
            }
            // For any other conversion request we return null – the method under test
            // will handle the null appropriately (or throw its own exception).
            return null;
        }
    };

    @Test
    public void testToTimestamp() {
        // --- Test conversion from a Long (epoch milliseconds) ---
        Long epochMillis = 1622548800123L;                     // 2021‑06‑01 12:00:00.123 UTC
        Timestamp tsFromLong = NumberConversions.toTimestamp(epochMillis, null);
        assertNotNull("Timestamp should not be null when converting from Long", tsFromLong);
        assertEquals("Timestamp time should match the Long value",
                     epochMillis.longValue(), tsFromLong.getTime());

        // --- Test conversion from a java.util.Date (which holds epoch milliseconds) ---
        // NumberConversions expects a Number, so we pass the Date's epoch value (a Long)
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date.getTime(), null);
        assertNotNull("Timestamp should not be null when converting from Date's epoch millis", tsFromDate);
        assertEquals("Timestamp time should match the Date value",
                     date.getTime(), tsFromDate.getTime());

        // --- Test conversion from a String that represents a numeric epoch value ---
        // The method delegates to the provided Converter for non‑numeric types.
        String epochString = epochMillis.toString();
        Timestamp tsFromString = NumberConversions.toTimestamp(epochString, SIMPLE_STRING_TO_LONG_CONVERTER);
        assertNotNull("Timestamp should not be null when converting from numeric String", tsFromString);
        assertEquals("Timestamp time should match the numeric String value",
                     epochMillis.longValue(), tsFromString.getTime());
    }
}
