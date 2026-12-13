package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toBigDecimal(Object, Converter)}.
 */
public class InstantConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal_fromInstant() {
        // Arrange: an Instant that represents 12345.6789 seconds since the epoch
        // 12345 seconds + 678,900,000 nanoseconds = 0.6789 seconds
        Instant instant = Instant.ofEpochSecond(12_345L, 678_900_000L);
        // Expected BigDecimal: 12345.6789
        BigDecimal expected = new BigDecimal("12345.6789");

        // A mock Converter is supplied because the method signature requires it,
        // but the conversion path for Instant does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        BigDecimal actual = InstantConversions.toBigDecimal(instant, mockConverter);

        // Assert: the result should match the expected BigDecimal value
        assertNotNull("Result should not be null", actual);
        assertEquals("Converted BigDecimal should match the expected value",
                     0, expected.compareTo(actual));
    }
}
