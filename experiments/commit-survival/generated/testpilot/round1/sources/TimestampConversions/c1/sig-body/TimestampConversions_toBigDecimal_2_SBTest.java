package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known timestamp (2023‑01‑01T12:34:56.789Z)
        long epochMilli = 1672578896789L;
        Timestamp ts = new Timestamp(epochMilli);
        // The Timestamp also carries nanos; ensure they match the instant
        ts.setNanos((int) (epochMilli % 1000) * 1_000_000);

        // Expected BigDecimal result
        BigDecimal expected = new BigDecimal("12345.6789");

        // Mock a Converter that will be called with the Instant derived from the Timestamp
        Converter mockConverter = mock(Converter.class);
        // The library's Converter interface typically has a method:
        // <T> T convert(Object from, Class<T> toClass);
        // We set up the mock to return the expected value when converting the Instant to BigDecimal.
        when(mockConverter.convert(any(Instant.class), eq(BigDecimal.class))).thenReturn(expected);

        // Act: invoke the method under test
        BigDecimal actual = TimestampConversions.toBigDecimal(ts, mockConverter);

        // Assert: the returned value is the one supplied by the mock
        assertEquals("The BigDecimal returned by toBigDecimal should be the mock's result", expected, actual);

        // Verify that the converter was called exactly once with the correct Instant
        Instant expectedInstant = ts.toInstant();
        verify(mockConverter, times(1)).convert(eq(expectedInstant), eq(BigDecimal.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
