package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.AbstractMap.SimpleEntry;

/**
 * Tests for {@link CaseInsensitiveMap#replaceRegistry(List)}.
 */
public class CaseInsensitiveMap_replaceRegistry_1_SDTest {

    /** Simple custom map used to verify that the registry replacement is honoured. */
    private static class DummyMap<K, V> extends HashMap<K, V> {
        DummyMap(int capacity) { super(capacity); }
        DummyMap() { super(); }
    }

    @Test
    public void testReplaceRegistry() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful replacement – the internal delegate map should be DummyMap
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> goodRegistry = new ArrayList<>();
        goodRegistry.add(new SimpleEntry<>(
                DummyMap.class,
                (Function<Integer, Map<?, ?>>) size -> new DummyMap<>(size)));

        // replace the static registry
        CaseInsensitiveMap.replaceRegistry(goodRegistry);

        // create a fresh CaseInsensitiveMap instance and inspect its delegate map
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        Object internalMap = mapField.get(ciMap);
        assertTrue("Internal map should be an instance of DummyMap after registry replacement",
                internalMap instanceof DummyMap);

        // --------------------------------------------------------------------
        // 2. Null argument – should throw NullPointerException
        // --------------------------------------------------------------------
        assertThrows(NullPointerException.class,
                () -> CaseInsensitiveMap.replaceRegistry(null));

        // --------------------------------------------------------------------
        // 3. List containing a null entry – should throw NullPointerException
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullEntryList = new ArrayList<>();
        nullEntryList.add(null);
        assertThrows(NullPointerException.class,
                () -> CaseInsensitiveMap.replaceRegistry(nullEntryList));

        // --------------------------------------------------------------------
        // 4. Duplicate Class entries – should throw IllegalArgumentException
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> duplicateList = new ArrayList<>();
        duplicateList.add(new SimpleEntry<>(
                DummyMap.class,
                (Function<Integer, Map<?, ?>>) size -> new DummyMap<>(size)));
        duplicateList.add(new SimpleEntry<>(
                DummyMap.class,
                (Function<Integer, Map<?, ?>>) size -> new DummyMap<>(size)));
        assertThrows(IllegalArgumentException.class,
                () -> CaseInsensitiveMap.replaceRegistry(duplicateList));
    }
}
