package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Map;

/**
 * Tests for {@link YearConversions#toMap(Object, Converter)}.
 */
public class YearConversions_toMap_12_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Year instance and a mock Converter (not used by the method)
        Year year = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);

        // Assert: the result should be a non‑null map containing exactly one entry:
        // key = YearConversions.YEAR, value = 2023
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        Object key = YearConversions.YEAR; // the constant key used by the conversion
        assertTrue("Map should contain the expected key", result.containsKey(key));
        assertEquals("Map should contain the correct year value", Integer.valueOf(2023), result.get(key));

        // Optionally verify the concrete map implementation (CompactLinkedMap)
        assertThat("Result should be a CompactLinkedMap", result, Matchers.instanceOf(CompactLinkedMap.class));
    }
}
