package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import org.mockito.Mockito;

import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_STest {

    @Test
    public void testToDouble() {
        // Arrange – a known epoch millisecond value
        long epochMillis = 1_600_000_000_123L; // 2020‑09‑13T12:26:40.123Z
        Date date = new Date(epochMillis);
        Instant instant = Instant.ofEpochMilli(epochMillis);

        // A mock Converter – the TimestampConversions implementation does not use it for
        // Date/Instant conversion, but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        double fromDate = TimestampConversions.toDouble(date, mockConverter);
        double fromInstant = TimestampConversions.toDouble(instant, mockConverter);

        // Assert – the double value should be the exact epoch milliseconds expressed as a double.
        // Use a small delta to guard against any floating‑point rounding that might occur.
        double expected = (double) epochMillis;
        assertThat("Conversion from java.util.Date should yield epoch milliseconds as double",
                fromDate, closeTo(expected, 0.000001));
        assertThat("Conversion from java.time.Instant should yield epoch milliseconds as double",
                fromInstant, closeTo(expected, 0.000001));
    }
}
