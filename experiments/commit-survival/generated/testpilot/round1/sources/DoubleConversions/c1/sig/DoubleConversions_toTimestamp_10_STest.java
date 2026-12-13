package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

public class DoubleConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Test conversion from Double (milliseconds with fractional part)
        Double doubleValue = 12345.678;
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(doubleValue, null);
        assertNotNull("Timestamp should not be null for a valid Double", tsFromDouble);
        // Whole milliseconds part
        assertEquals("Milliseconds part should be truncated", 12345L, tsFromDouble.getTime());
        // Fractional part should be converted to nanoseconds (0.678 ms = 678_000 ns)
        assertEquals("Nanoseconds should reflect the fractional milliseconds", 678_000, tsFromDouble.getNanos());

        // Test conversion from String representing a double value
        String stringValue = "9876.543";
        Timestamp tsFromString = DoubleConversions.toTimestamp(stringValue, null);
        assertNotNull("Timestamp should not be null for a valid String", tsFromString);
        assertEquals("Milliseconds part should be truncated from String", 9876L, tsFromString.getTime());
        // 0.543 ms = 543_000 ns
        assertEquals("Nanoseconds should reflect the fractional milliseconds from String", 543_000, tsFromString.getNanos());

        // Test conversion when the source object is null – should return null
        Timestamp tsFromNull = DoubleConversions.toTimestamp(null, null);
        assertNull("Timestamp should be null when source object is null", tsFromNull);
    }
}
