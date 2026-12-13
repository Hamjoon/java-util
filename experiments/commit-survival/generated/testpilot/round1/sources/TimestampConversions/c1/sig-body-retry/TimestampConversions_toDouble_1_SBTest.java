package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a java.sql.Timestamp representing 2.5 seconds after the epoch
        // Timestamp constructor takes milliseconds, so 2.5 seconds = 2500 ms.
        Timestamp timestamp = new Timestamp(2_500L);
        // Ensure the nanosecond component is set to 0 (the constructor already does this)
        timestamp.setNanos(0);

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to a double using the method under test
        double actual = TimestampConversions.toDouble(timestamp, mockConverter);

        // Assert: the result should be exactly 2.5 (within a tiny delta for floating‑point safety)
        assertEquals("The double conversion of a 2.5‑second Timestamp should be 2.5",
                     2.5, actual, 1e-12);
    }
}
