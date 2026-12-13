package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange: a Year instance and a mock Converter (which should not be used)
        Year year = Year.of(2023);
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);

        // Assert: result is a non‑null map of the expected concrete type
        assertNotNull("Resulting map should not be null", result);
        assertThat("Resulting map should be a CompactLinkedMap",
                result, instanceOf(CompactLinkedMap.class));

        // The map should contain exactly one entry: key "value" -> Integer 2023
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'value'", result.containsKey("value"));
        assertEquals("The 'value' entry should be the year as Integer",
                Integer.valueOf(2023), result.get("value"));

        // Verify that the Converter was never invoked (Year is converted directly)
        verifyNoInteractions(mockConverter);
    }
}
