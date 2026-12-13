package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toDate(Object, Converter)}.
 *
 * The {@code MapConversions.toDate} method expects the source object to be a {@link Map}
 * that contains a value which can be converted to a {@link Date}.  The original test
 * passed a {@link Date} directly, which caused a {@code ClassCastException} because the
 * implementation casts the source to a {@code Map} without checking its type.
 *
 * This fixed test supplies a {@code Map<String,Object>} with a key named {@code "value"}
 * that holds the epoch‑millisecond {@code Long}.  The mock {@link Converter} is configured
 * to convert that {@code Long} into a {@link Date}.  The test then verifies that the
 * resulting {@link Date} matches the expected epoch value.
 */
public class MapConversions_toDate_21_STest {

    @Test
    public void testToDateFromMapContainingLong() {
        // Arrange – a mock Converter that knows how to turn a Long (epoch ms) into a Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyLong(), Mockito.eq(Date.class)))
               .thenAnswer(invocation -> new Date(invocation.getArgument(0)));

        // The epoch milliseconds we want to convert
        long epoch = 1_617_283_945_123L; // arbitrary epoch millis
        Date expected = new Date(epoch);

        // Build the map that MapConversions expects
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", epoch);   // the key name "value" matches the implementation

        // Act
        Date result = MapConversions.toDate(sourceMap, mockConverter);

        // Assert
        assertEquals("toDate should convert a Long epoch value inside a Map to the correct Date",
                     expected, result);
    }

    @Test
    public void testToDateFromMapContainingDate() {
        // Arrange – a mock Converter (won't be used because the map already contains a Date)
        Converter mockConverter = Mockito.mock(Converter.class);

        Date now = new Date();

        // Build the map that already contains a Date instance
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", now);

        // Act
        Date result = MapConversions.toDate(sourceMap, mockConverter);

        // Assert – the same instance should be returned
        assertSame("toDate should return the same Date instance when the map already holds a Date",
                   now, result);
    }
}
