package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

/**
 * Tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 */
public class TimestampConversions_toDuration_5_SBTest {

    @Test
    public void testToDuration() {
        // ----- Normal conversion -------------------------------------------------
        // Create a Timestamp with a known epoch‑millisecond value.
        long epochMillis = 1_625_078_400_123L; // 2021‑07‑01T00:00:00.123Z
        Timestamp ts = new Timestamp(epochMillis);

        // The Converter argument is not used by the implementation, but we provide a mock
        // to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Perform the conversion.
        Duration actual = TimestampConversions.toDuration(ts, mockConverter);

        // Expected duration is the number of milliseconds since the epoch.
        Duration expected = Duration.ofMillis(epochMillis);

        // Verify the result.
        assertEquals("Duration should represent the exact number of milliseconds since epoch",
                     expected, actual);

        // ----- Invalid input handling --------------------------------------------
        // Passing an object that is not a java.sql.Timestamp should result in a
        // ClassCastException (the method casts without checking).
        Object notATimestamp = "I am not a Timestamp";

        try {
            TimestampConversions.toDuration(notATimestamp, mockConverter);
            fail("Expected ClassCastException when converting a non‑Timestamp object");
        } catch (ClassCastException e) {
            // Expected path – nothing to do.
        }
    }
}
