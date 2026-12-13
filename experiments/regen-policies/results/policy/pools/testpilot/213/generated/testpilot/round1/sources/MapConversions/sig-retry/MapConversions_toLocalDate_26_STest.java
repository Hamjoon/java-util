package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocalDate(Object, Converter)}.
 */
public class MapConversions_toLocalDate_26_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – create a map that represents a LocalDate
        LocalDate expected = LocalDate.of(2022, 5, 20);
        Map<String, Object> source = new HashMap<>();
        source.put("year", 2022);
        source.put("month", 5);
        source.put("day", 20);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion implementation casts the source to a Map, so we stub the
        // converter to return the expected LocalDate when it receives that map.
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(LocalDate.class)))
               .thenReturn(expected);

        // Act
        LocalDate actual = MapConversions.toLocalDate(source, mockConverter);

        // Assert
        assertEquals("The converted LocalDate should match the expected value", expected, actual);
        Mockito.verify(mockConverter).convert(Mockito.eq(source), Mockito.eq(LocalDate.class));
    }
}
