package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.Assert.*;

public class LocalDateConversions_toMap_15_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known LocalDate and a mock Converter (which should not be used)
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalDateConversions.toMap(date, mockConverter);

        // Assert: verify the map structure and contents
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the DATE key", result.containsKey(MapConversions.DATE));
        assertEquals("Value should be the ISO‑8601 string of the LocalDate",
                date.toString(), result.get(MapConversions.DATE));

        // Verify that the Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
