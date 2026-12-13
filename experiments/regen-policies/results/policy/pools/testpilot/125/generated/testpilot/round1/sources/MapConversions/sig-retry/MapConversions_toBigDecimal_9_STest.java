package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toBigDecimal_9_STest {

    // Simple custom class used to verify that a supplied Converter is consulted.
    private static class MyNumber { }

    @Test
    public void testToBigDecimal() {
        // -----------------------------------------------------------------
        // 1. Null input should return null.
        // -----------------------------------------------------------------
        Map<Class<?>, Converter> emptyMap = new HashMap<>();
        assertNull("Null source must produce null", MapConversions.toBigDecimal(null, emptyMap));

        // -----------------------------------------------------------------
        // 2. Integer conversion.
        // -----------------------------------------------------------------
        BigDecimal intResult = MapConversions.toBigDecimal(Integer.valueOf(7), emptyMap);
        assertNotNull(intResult);
        assertEquals(BigDecimal.valueOf(7), intResult);

        // -----------------------------------------------------------------
        // 3. Double conversion – use string constructor to avoid binary floating‑point issues.
        // -----------------------------------------------------------------
        BigDecimal doubleResult = MapConversions.toBigDecimal(Double.valueOf(3.14), emptyMap);
        assertNotNull(doubleResult);
        assertEquals(new BigDecimal("3.14"), doubleResult);

        // -----------------------------------------------------------------
        // 4. String conversion.
        // -----------------------------------------------------------------
        BigDecimal stringResult = MapConversions.toBigDecimal("12345.6789", emptyMap);
        assertNotNull(stringResult);
        assertEquals(new BigDecimal("12345.6789"), stringResult);

        // -----------------------------------------------------------------
        // 5. Custom object conversion via a supplied Converter.
        // -----------------------------------------------------------------
        MyNumber myNumber = new MyNumber();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("99.99");
        Mockito.when(mockConverter.convert(myNumber, BigDecimal.class)).thenReturn(expected);

        // Build a map that contains the mock converter for MyNumber.class
        Map<Class<?>, Converter> customMap = new HashMap<>();
        customMap.put(MyNumber.class, mockConverter);

        BigDecimal customResult = MapConversions.toBigDecimal(myNumber, customMap);
        assertNotNull(customResult);
        assertEquals(expected, customResult);

        // Verify that the mock was actually invoked.
        Mockito.verify(mockConverter).convert(myNumber, BigDecimal.class);
    }
}
