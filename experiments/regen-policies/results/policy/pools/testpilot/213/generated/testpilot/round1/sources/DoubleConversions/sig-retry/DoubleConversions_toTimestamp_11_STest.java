package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

/**
 * Tests for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 */
public class DoubleConversions_toTimestamp_11_STest {

    @Test
    public void testToTimestamp() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter (the implementation does not use it
        // for the Double → Timestamp conversion, but the method signature
        // requires it).
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // 1. Null input should throw NullPointerException.
        // ------------------------------------------------------------
        assertThrows("Null source must produce NPE",
                NullPointerException.class,
                () -> DoubleConversions.toTimestamp(null, mockConverter));

        // ------------------------------------------------------------
        // 2. Whole‑number Double (treated as milliseconds since epoch).
        // ------------------------------------------------------------
        Double wholeNumber = 0.0;
        Timestamp tsWhole = DoubleConversions.toTimestamp(wholeNumber, mockConverter);
        assertNotNull("Timestamp must not be null for a valid Double", tsWhole);
        assertEquals("Milliseconds part must match", 0L, tsWhole.getTime());
        assertEquals("Nanos part must be zero for a whole number", 0, tsWhole.getNanos());

        // ------------------------------------------------------------
        // 3. Double with a fractional millisecond component.
        //    Expected behaviour (as implemented in DoubleConversions):
        //    * The integral part becomes the epoch‑millisecond value.
        //    * The fractional part (fraction of a millisecond) is converted
        //      to nanoseconds and stored via Timestamp#setNanos.
        // ------------------------------------------------------------
        Double withFraction = 12_345.678;               // 12 345 ms + 0.678 ms
        long expectedMillis = 12_345L;                  // integral part
        int expectedNanos = (int) ((withFraction - expectedMillis) * 1_000_000); // 0.678 ms → 678 000 ns

        Timestamp expected = new Timestamp(expectedMillis);
        expected.setNanos(expectedNanos);

        Timestamp actual = DoubleConversions.toTimestamp(withFraction, mockConverter);
        assertNotNull("Timestamp must not be null for a Double with fraction", actual);
        assertEquals("Integral milliseconds must be preserved", expected.getTime(), actual.getTime());
        assertEquals("Fractional nanoseconds must be correctly calculated", expected.getNanos(), actual.getNanos());
    }
}
