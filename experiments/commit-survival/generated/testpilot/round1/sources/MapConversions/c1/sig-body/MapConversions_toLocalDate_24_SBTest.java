package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalDate_24_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – create a map that contains YEAR, MONTH and DAY entries
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, "2023");
        map.put(MapConversions.MONTH, "5");
        map.put(MapConversions.DAY, "17");

        // Mock a Converter that simply parses the supplied String to int
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("2023", int.class)).thenReturn(2023);
        Mockito.when(converter.convert("5", int.class)).thenReturn(5);
        Mockito.when(converter.convert("17", int.class)).thenReturn(17);

        // Act – invoke the method under test
        LocalDate result = MapConversions.toLocalDate(map, converter);

        // Assert – the result should be the expected LocalDate
        assertEquals(LocalDate.of(2023, 5, 17), result);

        // Verify that the converter was used exactly three times (once per field)
        Mockito.verify(converter).convert("2023", int.class);
        Mockito.verify(converter).convert("5", int.class);
        Mockito.verify(converter).convert("17", int.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
