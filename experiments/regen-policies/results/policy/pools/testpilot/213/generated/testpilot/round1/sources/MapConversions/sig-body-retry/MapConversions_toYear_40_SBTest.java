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
        // Mock a Converter that knows how to turn Numbers and Strings into a Year.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> {
                   Object source = invocation.getArgument(0);
                   Class<?> target = invocation.getArgument(1);
                   // Only handle conversion to Year – otherwise just return the source unchanged.
                   if (target == Year.class) {
                       if (source instanceof Number) {
                           return Year.of(((Number) source).intValue());
                       }
                       if (source instanceof String) {
                           return Year.of(Integer.parseInt((String) source));
                       }
                       if (source instanceof Year) {
                           return source;
                       }
                       // Fallback – let the real implementation (if any) deal with it.
                       return source;
                   }
                   // For all other target types just echo the source.
                   return source;
               });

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
