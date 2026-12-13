package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;
import java.util.AbstractMap.SimpleEntry;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CaseInsensitiveMap#replaceRegistry(List)}.
 * The test covers:
 * <ul>
 *   <li>Successful replacement of the internal registry and that new map instances use the supplied map type.</li>
 *   <li>Null‑pointer checks for the list, entries, keys and values.</li>
 *   <li>Duplicate class detection.</li>
 * </ul>
 */
public class CaseInsensitiveMap_replaceRegistry_1_SBDTest {

    @Test
    public void testReplaceRegistry() throws Exception {
        // --------------------------------------------------------------------
        // 1. Preserve the original registry so we can restore it after the test.
        // --------------------------------------------------------------------
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> originalRegistry =
                (AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) registryField.get(null);

        // --------------------------------------------------------------------
        // 2. Successful replacement – use TreeMap as the backing map type.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry = new ArrayList<>();
        newRegistry.add(new SimpleEntry<>(
                TreeMap.class,
                (Function<Integer, Map<?, ?>>) size -> new TreeMap<>()
        ));

        // replace the registry
        CaseInsensitiveMap.replaceRegistry(newRegistry);

        // create a fresh CaseInsensitiveMap and verify its internal map is a TreeMap
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        Field internalMapField = CaseInsensitiveMap.class.getDeclaredField("map");
        internalMapField.setAccessible(true);
        Object internalMap = internalMapField.get(ciMap);
        assertTrue("Internal map should be a TreeMap after registry replacement", internalMap instanceof TreeMap);

        // --------------------------------------------------------------------
        // 3. Null‑pointer checks – each should throw NullPointerException.
        // --------------------------------------------------------------------
        // a) null list
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException for null list");
        } catch (NullPointerException e) {
            // expected
        }

        // b) list containing a null entry
        try {
            List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
            list.add(null);
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException e) {
            // expected
        }

        // c) entry with null key
        try {
            List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
            list.add(new SimpleEntry<>(null, (Function<Integer, Map<?, ?>>) size -> new HashMap<>()));
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException e) {
            // expected
        }

        // d) entry with null value (function)
        try {
            List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
            list.add(new SimpleEntry<>(HashMap.class, null));
            CaseInsensitiveMap.replaceRegistry(list);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException e) {
            // expected
        }

        // --------------------------------------------------------------------
        // 4. Duplicate class detection – should throw IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> dupList = new ArrayList<>();
            dupList.add(new SimpleEntry<>(HashMap.class, (Function<Integer, Map<?, ?>>) size -> new HashMap<>()));
            dupList.add(new SimpleEntry<>(HashMap.class, (Function<Integer, Map<?, ?>>) size -> new HashMap<>()));
            CaseInsensitiveMap.replaceRegistry(dupList);
            fail("Expected IllegalArgumentException for duplicate class entries");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // --------------------------------------------------------------------
        // 5. Restore the original registry to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        registryField.set(null, originalRegistry);
    }
}
