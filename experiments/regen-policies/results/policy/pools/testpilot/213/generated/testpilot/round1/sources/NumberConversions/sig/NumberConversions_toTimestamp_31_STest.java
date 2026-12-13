package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_STest {

    @Test
    public void testToTimestamp() {
        // --- Test conversion from a Long (epoch milliseconds) ---
        Long epochMillis = 1622548800123L;                     // 2021‑06‑01 12:00:00.123 UTC
        Timestamp tsFromLong = NumberConversions.toTimestamp(epochMillis, null);
        assertNotNull("Timestamp should not be null when converting from Long", tsFromLong);
        assertEquals("Timestamp time should match the Long value", epochMillis.longValue(), tsFromLong.getTime());

        // --- Test conversion from a java.util.Date (which holds epoch milliseconds) ---
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, null);
        assertNotNull("Timestamp should not be null when converting from Date", tsFromDate);
        assertEquals("Timestamp time should match the Date value", date.getTime(), tsFromDate.getTime());

        // --- Test conversion from a String that represents a numeric epoch value ---
        // The method is expected to delegate to the Converter for non‑numeric types.
        // Passing null for the Converter should still succeed for a numeric String.
        String epochString = epochMillis.toString();
        Timestamp tsFromString = NumberConversions.toTimestamp(epochString, null);
        assertNotNull("Timestamp should not be null when converting from numeric String", tsFromString);
        assertEquals("Timestamp time should match the numeric String value", epochMillis.longValue(), tsFromString.getTime());
    }
}
