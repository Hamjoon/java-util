package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.Map;

/**
 * Tests for the static {@code Converter.convert(Object, Class<T>)} method.
 */
public class Converter_convert_1_SBDTest {

    @Test
    public void testConvert() {
        // 1. Simple String → Integer conversion
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. String → Boolean conversion (case‑insensitive)
        Boolean boolResult = Converter.convert("TrUe", Boolean.class);
        assertTrue(boolResult);

        // 3. Null handling – wrapper type should yield null
        String nullString = Converter.convert(null, String.class);
        assertNull(nullString);

        // 4. Null handling – primitive type should yield default value (0 for int)
        // The static method returns the boxed primitive when a primitive class is supplied.
        Integer primitiveIntResult = Converter.convert(null, int.class);
        assertEquals(Integer.valueOf(0), primitiveIntResult);

        // 5. Array → List conversion
        String[] sourceArray = {"apple", "banana", "cherry"};
        @SuppressWarnings("unchecked")
        List<String> listResult = (List<String>) Converter.convert(sourceArray, List.class);
        assertThat(listResult, Matchers.contains("apple", "banana", "cherry"));

        // 6. Map → UUID conversion (demonstrates a more complex built‑in conversion)
        // The map uses the keys expected by the converter: "mostSigBits" and "leastSigBits".
        Map<String, Object> uuidMap = Map.of(
                "mostSigBits", 0x0123456789ABCDEFL,
                "leastSigBits", 0xFEDCBA9876543210L
        );
        java.util.UUID uuidResult = Converter.convert(uuidMap, java.util.UUID.class);
        assertEquals(new java.util.UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L), uuidResult);
    }
}
