package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // Direct Long instance – should be returned unchanged
        Long direct = 42L;
        assertEquals(direct, MapConversions.toLong(direct, null));

        // Integer – should be converted via Number.longValue()
        Integer intVal = 7;
        assertEquals(Long.valueOf(7L), MapConversions.toLong(intVal, null));

        // Numeric String – should be parsed
        assertEquals(Long.valueOf(123L), MapConversions.toLong("123", null));

        // Non‑numeric String – parsing fails, method should return null
        assertNull(MapConversions.toLong("abc", null));

        // Custom object – conversion should be delegated to the supplied Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter.convert(Object value, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Long.class)))
               .thenReturn(999L);

        Long result = MapConversions.toLong(custom, mockConverter);
        assertEquals(Long.valueOf(999L), result);
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
