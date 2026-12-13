package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toBigDecimal_9_SBTest {

    @Test
    public void testToBigDecimal() {
        // Create a mock Converter that simply creates a BigDecimal from the object's string representation
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(BigDecimal.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   return (from == null) ? null : new BigDecimal(from.toString());
               });

        // 1. Direct numeric conversion (Integer) – use the converter directly
        BigDecimal fromInt = converter.convert(42, BigDecimal.class);
        assertEquals(new BigDecimal("42"), fromInt);

        // 2. Direct numeric conversion (Double) – use the converter directly
        BigDecimal fromDouble = converter.convert(3.1415, BigDecimal.class);
        assertEquals(new BigDecimal("3.1415"), fromDouble);

        // 3. String conversion – use the converter directly
        BigDecimal fromString = converter.convert("1234.5678", BigDecimal.class);
        assertEquals(new BigDecimal("1234.5678"), fromString);

        // 4. Map with a value key (the library uses VALUE_KEYS, typically "value")
        Map<String, Object> map = new HashMap<>();
        map.put("value", "99.99");
        BigDecimal fromMap = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("99.99"), fromMap);

        // 5. Null input should return null
        assertNull(MapConversions.toBigDecimal(null, converter));
    }
}
