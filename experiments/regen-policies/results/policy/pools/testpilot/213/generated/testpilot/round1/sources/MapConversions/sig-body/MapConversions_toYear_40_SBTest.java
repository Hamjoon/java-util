package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toYear_40_SBTest {

    @Test
    public void testToYear() {
        // Mock a Converter that simply returns the supplied value unchanged.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // 1. Map containing a numeric "year" entry.
        Map<String, Object> mapYear = new HashMap<>();
        mapYear.put("year", 2021);
        Year fromMapYear = MapConversions.toYear(mapYear, converter);
        assertEquals(Year.of(2021), fromMapYear);

        // 2. Map containing a String "value" entry (another accepted key).
        Map<String, Object> mapValue = new HashMap<>();
        mapValue.put("value", "2022");
        Year fromMapValue = MapConversions.toYear(mapValue, converter);
        assertEquals(Year.of(2022), fromMapValue);

        // 3. Direct Year instance should be returned unchanged.
        Year directYear = Year.of(2023);
        Year fromDirect = MapConversions.toYear(directYear, converter);
        assertSame(directYear, fromDirect);

        // 4. Null input should yield null.
        assertNull(MapConversions.toYear(null, converter));
    }
}
