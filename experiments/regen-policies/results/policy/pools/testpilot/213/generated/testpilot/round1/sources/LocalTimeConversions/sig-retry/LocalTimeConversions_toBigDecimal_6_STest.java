package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} as the source value,
 * which caused a {@code ClassCastException} because the implementation casts
 * the source to {@link LocalTime} without an {@code instanceof} check.
 *
 * This fixed version only supplies a {@link LocalTime} instance (the only
 * supported source type) and verifies that the conversion result is correct.
 * It also confirms that the supplied {@link Converter} is *not* used for a
 * {@code LocalTime} source.
 */
public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal_WithLocalTime() {
        // 12:34:56.789123456  ->  45296.789123456 seconds since midnight
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        BigDecimal expected = new BigDecimal("45296.789123456");

        // Create a mock Converter – it should never be invoked for a LocalTime source
        Converter mockConverter = Mockito.mock(Converter.class);

        // Perform the conversion
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);

        // Verify the numeric value is as expected
        assertEquals("LocalTime should be converted to the correct BigDecimal representation",
                     expected, actual);

        // Ensure the mock Converter was never called
        Mockito.verifyNoInteractions(mockConverter);
    }
}
