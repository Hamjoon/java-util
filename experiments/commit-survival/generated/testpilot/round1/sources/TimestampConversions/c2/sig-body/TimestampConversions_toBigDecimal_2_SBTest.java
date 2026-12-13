package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the TimestampConversions.toBigDecimal(Object, Converter) method.
 */
public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a known Timestamp and the expected Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp timestamp = Timestamp.from(instant);

        // Expected BigDecimal result
        BigDecimal expected = new BigDecimal("12345.6789");

        // Mock a Converter that will return the expected value when asked to convert the Instant to BigDecimal
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq(instant), eq(BigDecimal.class))).thenReturn(expected);

        // Act: invoke the method under test
        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, mockConverter);

        // Assert: the returned value matches the expected BigDecimal
        assertEquals("The converted BigDecimal should match the mock's return value", expected, actual);

        // Verify that the converter was called exactly once with the correct Instant and target class
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(instant), eq(BigDecimal.class));
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
