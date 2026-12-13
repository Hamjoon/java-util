package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Tests that {@code LocalTimeConversions.toAtomicInteger(Object, Converter)} correctly
 * converts a {@link String} representation of a number to an {@link AtomicInteger}
 * using a {@link Converter}. The test also verifies that the conversion respects the
 * integer truncation performed by the method (i.e., the long value is cast to {@code int}
 * before constructing the {@code AtomicInteger}).
 */
public class LocalTimeConversions_toAtomicInteger_7_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: a plain Converter with default options – it already knows how to
        // convert a String to a Long via its built‑in conversion mechanisms.
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test with a numeric string.
        String numericString = "12345";
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(numericString, converter);

        // Assert: the AtomicInteger should contain the integer value 12345.
        assertNotNull("Resulting AtomicInteger must not be null", result);
        assertThat("AtomicInteger value should match the converted long cast to int",
                result.get(), is(12345));

        // Additional sanity check: ensure that a value exceeding Integer.MAX_VALUE is
        // correctly truncated (as per the cast to int inside the implementation).
        String largeNumber = String.valueOf((long) Integer.MAX_VALUE + 10L);
        AtomicInteger truncatedResult = LocalTimeConversions.toAtomicInteger(largeNumber, converter);
        int expectedTruncated = (int) (Integer.MAX_VALUE + 10L);
        assertThat("Value should be truncated to int range", truncatedResult.get(), is(expectedTruncated));
    }
}
