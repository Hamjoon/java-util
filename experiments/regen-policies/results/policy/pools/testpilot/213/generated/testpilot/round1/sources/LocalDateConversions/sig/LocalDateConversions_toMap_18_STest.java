package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toMap(Object, Converter)}.
 */
public class LocalDateConversions_toMap_18_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDate instance and a dummy Converter
        LocalDate date = LocalDate.of(2021, 12, 31);
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert the LocalDate to a Map
        Map<String, Object> result = LocalDateConversions.toMap(date, converter);

        // Assert – the map contains the expected keys/values
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertEquals("Year entry is incorrect", 2021, result.get("year"));
        assertEquals("Month entry is incorrect", 12, result.get("month"));
        assertEquals("Day entry is incorrect", 31, result.get("day"));
    }
}
