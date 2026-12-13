package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // Arrange – a LocalTime with a non‑zero nanosecond component
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        long expected = localTime.toNanoOfDay();

        // Act & Assert – conversion from a LocalTime instance
        assertEquals("Conversion from LocalTime should yield nanoseconds of day",
                expected, LocalTimeConversions.toLong(localTime, null));

        // Act & Assert – conversion from the standard ISO‑8601 string representation
        String isoString = localTime.toString(); // e.g. "13:45:30.123456789"
        assertEquals("Conversion from ISO‑8601 string should yield same nanoseconds",
                expected, LocalTimeConversions.toLong(isoString, null));

        // Act & Assert – conversion when a (unused) Converter mock is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals("Conversion with a mock Converter should still yield same nanoseconds",
                expected, LocalTimeConversions.toLong(localTime, mockConverter));
    }
}
