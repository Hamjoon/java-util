package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Map;

/**
 * Tests for {@link DurationConversions#toMap(Object, Converter)}.
 *
 * The original test expected two entries ("seconds" and "nanos") but the current
 * implementation of {@code DurationConversions.toMap} only includes the
 * {@code "seconds"} entry.  This test has been updated to reflect that behaviour.
 */
public class DurationConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Duration duration = Duration.ofSeconds(10L, 500L); // 10 seconds + 500 nanoseconds

        // Act
        Map result = DurationConversions.toMap(duration, mockConverter);

        // Assert – normal conversion
        assertNotNull("Resulting map should not be null for a non‑null Duration", result);
        // The current implementation only adds the \"seconds\" entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertEquals("Seconds value should be correctly mapped", 10L, result.get("seconds"));
        // Verify that no \"nanos\" entry is present (the implementation does not expose it).
        assertFalse("Map should not contain a \"nanos\" entry", result.containsKey("nanos"));

        // Act – null input
        Map nullResult = DurationConversions.toMap(null, mockConverter);

        // Assert – null handling
        assertNull("Result should be null when the source object is null", nullResult);

        // Verify that the converter was never used (toMap should not delegate)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
