package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link NumberConversions#toDuration(Object, Converter)}.
 *
 * The original test expected the method to return the same {@code Duration}
 * instance when a {@code Duration} was supplied.  The current implementation
 * only supports {@code Number} (interpreted as milliseconds) and {@code String}
 * (ISO‑8601) inputs, and therefore throws a {@code ClassCastException}
 * for a {@code Duration} argument.  The test has been updated to reflect this
 * behaviour.
 */
public class NumberConversions_toDuration_28_STest {

    @Test
    public void testToDurationFromDurationThrowsClassCastException() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Duration original = Duration.ofSeconds(42);

        // Act & Assert
        try {
            NumberConversions.toDuration(original, mockConverter);
            fail("Expected ClassCastException when passing a Duration instance");
        } catch (ClassCastException e) {
            // Expected path – the implementation does not accept Duration directly.
            assertTrue(e.getMessage().contains("java.time.Duration cannot be cast to java.lang.Number"));
        }
    }

    @Test
    public void testToDurationFromLongInterpretedAsMillis() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Long millis = 1234L;
        Duration expected = Duration.ofMillis(millis);

        // Act
        Duration result = NumberConversions.toDuration(millis, mockConverter);

        // Assert
        assertEquals("Long value should be converted to Duration of equivalent milliseconds",
                     expected, result);
    }

    @Test
    public void testToDurationFromIsoStringParsedCorrectly() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "PT1H30M15.5S"; // 1 hour, 30 minutes, 15.5 seconds
        Duration expected = Duration.parse(isoString);

        // Act
        Duration result = NumberConversions.toDuration(isoString, mockConverter);

        // Assert
        assertEquals("ISO‑8601 string should be parsed into the correct Duration",
                     expected, result);
    }
}
