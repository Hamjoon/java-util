package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toBigDecimal_9_STest {

    @Test
    public void testToBigDecimal() {
        // 1. null input should return null – use an empty converter map
        assertNull(MapConversions.toBigDecimal(null, Collections.emptyMap()));

        // 2. Input already a BigDecimal should be returned unchanged
        BigDecimal bdOriginal = new BigDecimal("123.456");
        BigDecimal bdResult = MapConversions.toBigDecimal(bdOriginal, Collections.emptyMap());
        assertSame("Should return the same BigDecimal instance", bdOriginal, bdResult);

        // 3. Numeric input (Integer) should be converted to BigDecimal with same value
        Integer intValue = 42;
        BigDecimal expectedFromInt = new BigDecimal(intValue);
        BigDecimal actualFromInt = MapConversions.toBigDecimal(intValue, Collections.emptyMap());
        assertEquals("Integer should be converted to equivalent BigDecimal", expectedFromInt, actualFromInt);

        // 4. String input representing a decimal number should be converted correctly
        String strValue = "9876.54321";
        BigDecimal expectedFromString = new BigDecimal(strValue);
        BigDecimal actualFromString = MapConversions.toBigDecimal(strValue, Collections.emptyMap());
        assertEquals("String numeric value should be converted to equivalent BigDecimal", expectedFromString, actualFromString);

        // 5. Non‑standard object should be delegated to the provided Converter via the map
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal converterResult = new BigDecimal("999.99");
        // Configure mock: when convert is called with customObj and BigDecimal.class, return converterResult
        Mockito.when(mockConverter.convert(customObj, BigDecimal.class)).thenReturn(converterResult);

        // Build a map that contains the mock converter for Object.class
        Map<Class<?>, Converter> converterMap = new HashMap<>();
        converterMap.put(Object.class, mockConverter);

        BigDecimal actualFromCustom = MapConversions.toBigDecimal(customObj, converterMap);
        assertEquals("Converter should be used for unknown types", converterResult, actualFromCustom);
        // Verify that the mock was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, BigDecimal.class);
    }
}
