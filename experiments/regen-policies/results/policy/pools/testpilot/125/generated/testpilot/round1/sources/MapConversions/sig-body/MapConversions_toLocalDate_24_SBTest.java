package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toLocalDate_24_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – create a map that contains the required YEAR, MONTH and DAY entries
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, "2023");
        map.put(MapConversions.MONTH, "5");
        map.put(MapConversions.DAY, "15");

        // Mock a Converter that will be used by MapConversions.toLocalDate
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("2023", int.class)).thenReturn(2023);
        Mockito.when(converter.convert("5", int.class)).thenReturn(5);
        Mockito.when(converter.convert("15", int.class)).thenReturn(15);

        // Act – invoke the method under test
        LocalDate result = MapConversions.toLocalDate(map, converter);

        // Assert – verify the result is the expected LocalDate
        assertEquals(LocalDate.of(2023, 5, 15), result);

        // Verify that the converter was called exactly three times with the correct arguments
        Mockito.verify(converter).convert("2023", int.class);
        Mockito.verify(converter).convert("5", int.class);
        Mockito.verify(converter).convert("15", int.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
