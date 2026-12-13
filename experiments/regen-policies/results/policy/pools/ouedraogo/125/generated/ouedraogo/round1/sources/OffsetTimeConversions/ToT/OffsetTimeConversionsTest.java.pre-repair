package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // Helper method to create a simple Converter instance.
    // The Converter constructor accepts a ConverterOptions argument; passing null is sufficient for our tests.
    private static Converter createConverter() {
        return new Converter(null);
    }

    /**
     * Verify that {@code OffsetTimeConversions.toString} returns the ISO‑8601 representation
     * of the supplied {@link OffsetTime}.
     */
    @Test
    public void testToStringTypical() {
        // Arrange
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHoursMinutes(5, 30));
        Converter converter = createConverter();

        // Act
        String result = OffsetTimeConversions.toString(offsetTime, converter);

        // Assert
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals("The string representation should match ISO_OFFSET_TIME format", expected, result);
    }

    /**
     * Verify that passing {@code null} to {@code toString} results in a {@link NullPointerException}.
     * The method casts the input to {@link OffsetTime} without a null check.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        // Arrange
        Converter converter = createConverter();

        // Act
        OffsetTimeConversions.toString(null, converter);

        // Assert – expecting exception
    }

    /**
     * Verify that {@code OffsetTimeConversions.toMap} creates a map containing a single entry
     * with the key defined by {@code MapConversions.TIME} (expected to be the literal "time")
     * and the value equal to {@link OffsetTime#toString()}.
     */
    @Test
    public void testToMapTypical() {
        // Arrange
        OffsetTime offsetTime = OffsetTime.of(23, 59, 59, 123_456_789,
                ZoneOffset.ofHoursMinutes(-4, -15));
        Converter converter = createConverter();

        // Act
        Map<String, Object> map = OffsetTimeConversions.toMap(offsetTime, converter);

        // Assert
        assertNotNull("Map should not be null", map);
        // The map implementation used by the conversion is CompactMap
        assertTrue("Map should be an instance of CompactMap", map instanceof CompactMap);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // The key is defined in MapConversions.TIME; we use the literal expected value.
        final String expectedKey = "time"; // MapConversions.TIME is expected to be "time"
        assertTrue("Map should contain the key 'time'", map.containsKey(expectedKey));

        Object value = map.get(expectedKey);
        assertNotNull("Value for key 'time' should not be null", value);
        assertEquals("Value should be the OffsetTime's string representation",
                offsetTime.toString(), value);
    }

    /**
     * Verify that passing {@code null} to {@code toMap} results in a {@link NullPointerException}.
     * The method casts the input to {@link OffsetTime} without a null check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        // Arrange
        Converter converter = createConverter();

        // Act
        OffsetTimeConversions.toMap(null, converter);

        // Assert – expecting exception
    }

    /**
     * Additional edge case: ensure that the map returned by {@code toMap} preserves insertion order.
     * Although {@code CompactMap} is built with {@code insertionOrder()}, we assert that the iterator
     * yields entries in the order they were added (there is only one entry, but this confirms the
     * contract for future extensions).
     */
    @Test
    public void testToMapInsertionOrderPreserved() {
        // Arrange
        OffsetTime offsetTime = OffsetTime.of(01, 02, 03, 0, ZoneOffset.UTC);
        Converter converter = createConverter();

        // Act
        Map<String, Object> map = OffsetTimeConversions.toMap(offsetTime, converter);

        // Assert
        // The map should have exactly one entry; we check the iterator order.
        assertEquals("Map should have one entry", 1, map.entrySet().size());
        String firstKey = map.entrySet().iterator().next().getKey();
        assertEquals("The sole key should be 'time'", "time", firstKey);
    }
}
