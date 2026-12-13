package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Map;

public class LocalDateConversions_toMap_15_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a LocalDate and a mock Converter (the method does not use the converter)
        LocalDate date = LocalDate.of(2021, 12, 31);
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = LocalDateConversions.toMap(date, converter);

        // Assert: result is a non‑null map containing exactly one entry with the correct key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertThat("Map should contain the DATE key with the ISO‑8601 string of the LocalDate",
                result, Matchers.hasEntry(MapConversions.DATE, date.toString()));

        // Additionally verify that the concrete implementation is a CompactMap with insertion order
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }
}
