package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstant() {
        // Direct conversion from a Long value – should map to the exact epoch millisecond.
        Instant fromLong = NumberConversions.toInstant(0L, null);
        assertEquals("Instant from Long 0 should be the epoch", Instant.EPOCH, fromLong);

        // Conversion from an Integer value – the method should treat it as a long millisecond count.
        Instant fromInt = NumberConversions.toInstant(12345, null);
        assertEquals("Instant from Integer 12345 should match epoch milli 12345",
                Instant.ofEpochMilli(12345L), fromInt);

        // Conversion from a Double value – the fractional part should be discarded via longValue().
        Instant fromDouble = NumberConversions.toInstant(9876.543, null);
        assertEquals("Instant from Double 9876.543 should match epoch milli 9876",
                Instant.ofEpochMilli(9876L), fromDouble);
    }
}
