package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Map;

import static org.junit.Assert.*;

public class YearConversions_toMap_12_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Year instance and a mock Converter (the method does not use the converter)
        Year year = Year.of(2023);
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, converter);

        // Assert: verify the map contents and type
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The conversion logic uses the literal key "year" for the map representation
        final String YEAR_KEY = "year";

        assertTrue("Map should contain the YEAR key", result.containsKey(YEAR_KEY));
        assertEquals("The YEAR key should map to the correct year value",
                2023, result.get(YEAR_KEY));

        // Optional: ensure the concrete implementation is CompactMap (as per the conversion logic)
        assertTrue("Resulting map should be an instance of CompactMap",
                result instanceof CompactMap);
    }
}
