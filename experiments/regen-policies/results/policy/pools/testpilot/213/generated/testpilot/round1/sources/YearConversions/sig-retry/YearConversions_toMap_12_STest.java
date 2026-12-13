package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange
        Converter converter = mock(Converter.class);
        Year year = Year.of(1999);

        // Act
        Map<?, ?> result = YearConversions.toMap(year, converter);

        // Assert – correct conversion of a Year instance
        assertNotNull("Resulting map should not be null for a Year instance", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The actual key used by YearConversions is "year" (not "value")
        assertTrue("Map should contain the key 'year'", result.containsKey("year"));
        assertEquals("The 'year' entry should be the numeric year", 1999, result.get("year"));

        // Act – passing an unsupported type should yield null
        Map<?, ?> nullResult = YearConversions.toMap("not a year", converter);

        // Assert – unsupported type handling
        assertNull("Result should be null when the source object is not a Year", nullResult);
    }
}
