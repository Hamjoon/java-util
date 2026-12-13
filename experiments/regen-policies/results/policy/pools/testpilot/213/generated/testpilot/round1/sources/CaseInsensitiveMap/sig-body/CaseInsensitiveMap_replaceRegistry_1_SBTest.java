package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replaceRegistry_1_SBTest {

    @Test
    public void testReplaceRegistry() throws Exception {
        // -----------------------------------------------------------------
        // 1) Verify that a well‑formed registry list is accepted and stored.
        // -----------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> goodRegistry = new ArrayList<>();

        // entry 1 – use java.util.HashMap as the map type
        Function<Integer, ? extends Map<?, ?>> hashMapFactory = size -> new java.util.HashMap<>(size);
        goodRegistry.add(new AbstractMap.SimpleEntry<>(java.util.HashMap.class, hashMapFactory));

        // entry 2 – use java.util.TreeMap as the map type
        Function<Integer, ? extends Map<?, ?>> treeMapFactory = size -> new java.util.TreeMap<>();
        goodRegistry.add(new AbstractMap.SimpleEntry<>(java.util.TreeMap.class, treeMapFactory));

        // invoke the method under test – should not throw
        CaseInsensitiveMap.replaceRegistry(goodRegistry);

        // Use reflection to read the private static field that holds the registry.
        // The implementation uses a field named "mapRegistry".  It may be a plain List
        // or an AtomicReference<List<…>>; we handle both possibilities.
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        registryField.setAccessible(true);
        Object fieldValue = registryField.get(null); // static field

        List<?> storedList;
        if (fieldValue instanceof java.util.concurrent.atomic.AtomicReference) {
            storedList = (List<?>) ((java.util.concurrent.atomic.AtomicReference<?>) fieldValue).get();
        } else if (fieldValue instanceof List) {
            storedList = (List<?>) fieldValue;
        } else {
            throw new IllegalStateException("Unexpected type for mapRegistry field: " + fieldValue);
        }

        // The stored list must be unmodifiable and contain exactly the two entries we added.
        assertEquals("Registry size after replaceRegistry", 2, storedList.size());
        assertTrue("Registry should be unmodifiable", storedList.getClass().getName().contains("Unmodifiable"));
        // Verify that the classes are present in the same order.
        assertEquals(java.util.HashMap.class, ((Map.Entry<?, ?>) storedList.get(0)).getKey());
        assertEquals(java.util.TreeMap.class, ((Map.Entry<?, ?>) storedList.get(1)).getKey());

        // -----------------------------------------------------------------
        // 2) Verify that a duplicate class entry causes IllegalArgumentException.
        // -----------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> duplicateRegistry = new ArrayList<>();
        duplicateRegistry.add(new AbstractMap.SimpleEntry<>(java.util.HashMap.class, hashMapFactory));
        duplicateRegistry.add(new AbstractMap.SimpleEntry<>(java.util.HashMap.class, treeMapFactory)); // duplicate key

        try {
            CaseInsensitiveMap.replaceRegistry(duplicateRegistry);
            fail("Expected IllegalArgumentException due to duplicate map type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Duplicate map type"));
        }
    }
}
