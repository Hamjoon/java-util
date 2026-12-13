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
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Seconds value should be correctly mapped", 10L, result.get("seconds"));
        assertEquals("Nanos value should be correctly mapped", 500, result.get("nanos"));

        // Act – null input
        Map nullResult = DurationConversions.toMap(null, mockConverter);

        // Assert – null handling
        assertNull("Result should be null when the source object is null", nullResult);

        // Verify that the converter was never used (toMap should not delegate)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
