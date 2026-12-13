package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

public class DoubleConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Test conversion from Double (seconds with fractional part)
        Double doubleValue = 12345.678;
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(doubleValue, null);
        assertNotNull("Timestamp should not be null for a valid Double", tsFromDouble);
        // Whole milliseconds part (seconds * 1000)
        assertEquals("Milliseconds part should be converted from seconds", 12_345_678L, tsFromDouble.getTime());
        // Fractional part should be converted to nanoseconds (0.678 s = 678_000_000 ns)
        assertEquals("Nanoseconds should reflect the fractional seconds", 678_000_000, tsFromDouble.getNanos());

        // Test conversion from String representing a double value (seconds)
        String stringValue = "9876.543";
        Timestamp tsFromString = DoubleConversions.toTimestamp(stringValue, null);
        assertNotNull("Timestamp should not be null for a valid String", tsFromString);
        // Whole milliseconds part (seconds * 1000)
        assertEquals("Milliseconds part should be converted from seconds in String", 9_876_543L, tsFromString.getTime());
        // 0.543 s = 543_000_000 ns
        assertEquals("Nanoseconds should reflect the fractional seconds from String", 543_000_000, tsFromString.getNanos());

        // Test conversion when the source object is null – should return null
        Timestamp tsFromNull = DoubleConversions.toTimestamp(null, null);
        assertNull("Timestamp should be null when source object is null", tsFromNull);
    }
}
