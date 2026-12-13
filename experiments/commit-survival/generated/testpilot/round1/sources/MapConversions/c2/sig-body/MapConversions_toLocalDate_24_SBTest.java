package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toLocalDate_24_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a map containing YEAR, MONTH, DAY entries
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, "2020");
        map.put(MapConversions.MONTH, "5");
        map.put(MapConversions.DAY, "15");

        // Mock a Converter that simply returns the integer value of the supplied string
        Converter converter = mock(Converter.class);
        when(converter.convert("2020", int.class)).thenReturn(2020);
        when(converter.convert("5", int.class)).thenReturn(5);
        when(converter.convert("15", int.class)).thenReturn(15);

        // Act: invoke the method under test
        LocalDate result = MapConversions.toLocalDate(map, converter);

        // Assert: verify the result is the expected LocalDate
        assertEquals(LocalDate.of(2020, 5, 15), result);

        // Verify that the converter was called exactly once for each map entry
        verify(converter, times(1)).convert("2020", int.class);
        verify(converter, times(1)).convert("5", int.class);
        verify(converter, times(1)).convert("15", int.class);
        verifyNoMoreInteractions(converter);
    }
}
