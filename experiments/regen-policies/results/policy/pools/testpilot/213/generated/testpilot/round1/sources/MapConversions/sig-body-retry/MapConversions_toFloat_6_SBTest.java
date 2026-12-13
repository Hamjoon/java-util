package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Simple numeric types
        assertEquals(Float.valueOf(5f), MapConversions.toFloat(5, converter));
        assertEquals(Float.valueOf(2.5f), MapConversions.toFloat(2.5d, converter));
        assertEquals(Float.valueOf(-3f), MapConversions.toFloat(-3L, converter));

        // String that can be parsed as a float
        assertEquals(Float.valueOf(3.14f), MapConversions.toFloat("3.14", converter));

        // Null input should return null
        assertNull(MapConversions.toFloat(null, converter));

        // Map with a value under the standard key ("value")
        Map<String, Object> map = new HashMap<>();
        map.put("value", "7.5");
        assertEquals(Float.valueOf(7.5f), MapConversions.toFloat(map, converter));

        // Map with a value under an alternative key that the dispatch method also recognises
        map.clear();
        map.put("float", 9);
        assertEquals(Float.valueOf(9f), MapConversions.toFloat(map, converter));
    }
}
