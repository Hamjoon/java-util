package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class MapConversions_toYearMonth_34_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange – create a map that contains the expected YEAR and MONTH entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 5);

        // Mock a Converter that simply returns the supplied integer values when asked to convert to int
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(eq(2021), eq(int.class))).thenReturn(2021);
        when(converter.convert(eq(5), eq(int.class))).thenReturn(5);

        // Act – invoke the method under test
        YearMonth result = MapConversions.toYearMonth(map, converter);

        // Assert – verify that the correct YearMonth instance is produced
        assertNotNull("Result should not be null", result);
        assertEquals("Year should match", 2021, result.getYear());
        assertEquals("Month should match", 5, result.getMonthValue());

        // Verify that the converter was called exactly twice with the expected arguments
        Mockito.verify(converter).convert(eq(2021), eq(int.class));
        Mockito.verify(converter).convert(eq(5), eq(int.class));
        Mockito.verifyNoMoreInteractions(converter);
    }
}
