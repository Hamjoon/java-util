package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link BigIntegerConversions#toCalendar(Object, Converter)}.
 */
public class BigIntegerConversions_toCalendar_6_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a known epoch in milliseconds and the corresponding nanoseconds value.
        long epochMillis = 1622548800000L; // 2021-06-01T00:00:00Z
        BigInteger epochNanos = BigInteger.valueOf(epochMillis).multiply(BigInteger.valueOf(1_000_000L));

        // Mock a Converter that returns a specific TimeZone via its Options.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test.
        Calendar result = BigIntegerConversions.toCalendar(epochNanos, mockConverter);

        // Assert: the Calendar should have the correct time in milliseconds and the expected TimeZone.
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar timeInMillis should match the original epoch milliseconds",
                epochMillis, result.getTimeInMillis());
        assertEquals("Calendar TimeZone should be the one supplied by the Converter",
                utc, result.getTimeZone());
    }
}
