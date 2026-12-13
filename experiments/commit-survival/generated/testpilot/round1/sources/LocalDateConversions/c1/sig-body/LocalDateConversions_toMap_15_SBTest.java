package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Map;

/**
 * Tests for {@link LocalDateConversions#toMap(Object, Converter)}.
 */
public class LocalDateConversions_toMap_15_SBTest {

    @Test
    public void testToMap() {
        // Arrange
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Map<String, Object> result = LocalDateConversions.toMap(date, mockConverter);

        // Assert
        assertNotNull("Resulting map should not be null", result);
        // The implementation uses CompactLinkedMap, verify the concrete type
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // The map should contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        assertTrue("Map should contain the DATE key",
                result.containsKey(MapConversions.DATE));
        assertEquals("Value should be the ISO‑8601 string of the LocalDate",
                date.toString(),
                result.get(MapConversions.DATE));

        // Hamcrest style assertion for readability
        assertThat(result, Matchers.hasEntry(MapConversions.DATE, (Object) date.toString()));
    }
}
