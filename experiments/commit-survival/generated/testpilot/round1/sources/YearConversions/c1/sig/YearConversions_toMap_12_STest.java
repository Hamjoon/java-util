package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearConversions;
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
public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange: a Year instance and a mock Converter
        Year year = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);
        // The YearConversions implementation is expected to ask the converter to
        // convert the integer value of the Year (2023).  We make the mock return a
        // distinctive object so we can verify the map contains it.
        Object convertedValue = "converted-2023";
        Mockito.when(mockConverter.convert(Mockito.eq(2023), Mockito.any()))
               .thenReturn(convertedValue);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);

        // Assert: the result should be a non‑null map containing a single entry
        // with the key "value" (the key used by YearConversions) and the value
        // returned by the mock converter.
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the key 'value'", result.containsKey("value"));
        assertEquals("Map should contain the converted value", convertedValue, result.get("value"));

        // Verify that the converter was called exactly once with the integer year.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(2023), Mockito.any());
    }
}
