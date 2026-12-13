package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link MapConversions#toAtomicInteger(Map, String, Converter)}.
 *
 * The original test passed a raw value as the first argument, which caused a
 * {@code NullPointerException} because the implementation expects a {@code Map}
 * containing the value to be converted. This version supplies a proper map and
 * key for each test case.
 */
public class MapConversions_toAtomicInteger_15_STest {

    private static final String KEY = "value";

    @Test
    public void testToAtomicInteger() {
        // Mock Converter – used only for the fallback path
        Converter converter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. Null input should return null
        // -----------------------------------------------------------------
        Map<String, Object> nullMap = new HashMap<>();
        nullMap.put(KEY, null);
        assertNull("Null map entry should result in null", MapConversions.toAtomicInteger(nullMap, KEY, converter));

        // -----------------------------------------------------------------
        // 2. Input already an AtomicInteger – should be returned unchanged
        // -----------------------------------------------------------------
        AtomicInteger original = new AtomicInteger(7);
        Map<String, Object> atomicMap = new HashMap<>();
        atomicMap.put(KEY, original);
        AtomicInteger same = MapConversions.toAtomicInteger(atomicMap, KEY, converter);
        assertSame("AtomicInteger instance should be returned unchanged", original, same);

        // -----------------------------------------------------------------
        // 3. Numeric types – should be converted to a new AtomicInteger with the same int value
        // -----------------------------------------------------------------
        Map<String, Object> intMap = new HashMap<>();
        intMap.put(KEY, Integer.valueOf(5));
        AtomicInteger fromInt = MapConversions.toAtomicInteger(intMap, KEY, converter);
        assertEquals("Integer value should be converted correctly", 5, fromInt.get());

        Map<String, Object> longMap = new HashMap<>();
        longMap.put(KEY, Long.valueOf(123L));
        AtomicInteger fromLong = MapConversions.toAtomicInteger(longMap, KEY, converter);
        assertEquals("Long value should be converted correctly", 123, fromLong.get());

        // -----------------------------------------------------------------
        // 4. String containing a number – should be parsed
        // -----------------------------------------------------------------
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put(KEY, "99");
        AtomicInteger fromString = MapConversions.toAtomicInteger(stringMap, KEY, converter);
        assertEquals("String numeric value should be parsed correctly", 99, fromString.get());

        // -----------------------------------------------------------------
        // 5. Fallback to Converter for an unsupported type
        // -----------------------------------------------------------------
        Object custom = new Object();
        AtomicInteger delegated = new AtomicInteger(42);
        Mockito.when(converter.convert(custom, AtomicInteger.class)).thenReturn(delegated);

        Map<String, Object> customMap = new HashMap<>();
        customMap.put(KEY, custom);
        AtomicInteger fromCustom = MapConversions.toAtomicInteger(customMap, KEY, converter);
        assertSame("Converter result should be returned for unsupported types", delegated, fromCustom);
        Mockito.verify(converter).convert(custom, AtomicInteger.class);
    }
}
