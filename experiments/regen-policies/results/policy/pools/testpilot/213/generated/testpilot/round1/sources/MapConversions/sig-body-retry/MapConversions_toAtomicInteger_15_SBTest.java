package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class MapConversions_toAtomicInteger_15_SBTest {

    @Test
    public void testToAtomicInteger() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger resultSame = MapConversions.toAtomicInteger(original, converter);
        assertSame("AtomicInteger instance should be returned as‑is", original, resultSame);

        // 2. Numeric types should be converted to AtomicInteger with the same int value
        Integer intVal = 7;
        AtomicInteger resultFromInteger = MapConversions.toAtomicInteger(intVal, converter);
        assertNotNull(resultFromInteger);
        assertEquals(intVal.intValue(), resultFromInteger.intValue());

        Long longVal = 123L;
        AtomicInteger resultFromLong = MapConversions.toAtomicInteger(longVal, converter);
        assertNotNull(resultFromLong);
        assertEquals(longVal.intValue(), resultFromLong.intValue());

        // 3. String containing a number should be parsed
        String strVal = "56";
        AtomicInteger resultFromString = MapConversions.toAtomicInteger(strVal, converter);
        assertNotNull(resultFromString);
        assertEquals(Integer.parseInt(strVal), resultFromString.intValue());

        // 4. Map with a recognized value key should be extracted and converted
        Map<String, Object> map = new HashMap<>();
        map.put("value", "99");               // "value" is one of the VALUE_KEYS used by MapConversions
        AtomicInteger resultFromMap = MapConversions.toAtomicInteger(map, converter);
        assertNotNull(resultFromMap);
        assertEquals(99, resultFromMap.intValue());

        // 5. Null input should yield null (no conversion possible)
        assertNull("Null source should return null", MapConversions.toAtomicInteger(null, converter));
    }
}
