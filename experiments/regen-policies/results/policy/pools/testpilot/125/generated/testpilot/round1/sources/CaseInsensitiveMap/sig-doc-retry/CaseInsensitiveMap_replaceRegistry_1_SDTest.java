package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;
import java.lang.reflect.Field;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;   // <-- added import for Map.Entry

public class CaseInsensitiveMap_replaceRegistry_1_SDTest {

    // Simple custom map implementation used for the replacement test
    public static class MyMap<K, V> extends HashMap<K, V> {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testReplaceRegistry() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful replacement with a custom registry
        // -----------------------------------------------------------------
        List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> customRegistry = new ArrayList<>();
        // The function ignores the requested size – it just creates a new MyMap instance
        Function<Integer, Map<?, ?>> creator = size -> new MyMap<>();
        customRegistry.add(new SimpleEntry<>(MyMap.class, creator));

        // Perform the replacement
        CaseInsensitiveMap.replaceRegistry(customRegistry);

        // Verify via reflection that the internal static registry now contains our entry
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("registry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> storedRegistry =
                (List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        assertNotNull("Registry field should not be null after replacement", storedRegistry);
        assertEquals("Registry should contain exactly one entry", 1, storedRegistry.size());
        Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> storedEntry = storedRegistry.get(0);
        assertEquals("Stored entry key should be MyMap.class", MyMap.class, storedEntry.getKey());

        // -----------------------------------------------------------------
        // 2. Null argument should throw NullPointerException
        // -----------------------------------------------------------------
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException when passing null to replaceRegistry");
        } catch (NullPointerException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3. Duplicate Class entries should throw IllegalArgumentException
        // -----------------------------------------------------------------
        List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> duplicateRegistry = new ArrayList<>();
        duplicateRegistry.add(new SimpleEntry<>(MyMap.class, creator));
        duplicateRegistry.add(new SimpleEntry<>(MyMap.class, creator)); // duplicate

        try {
            CaseInsensitiveMap.replaceRegistry(duplicateRegistry);
            fail("Expected IllegalArgumentException when registry contains duplicate Class entries");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 4. Registry containing a null element should throw NullPointerException
        // -----------------------------------------------------------------
        List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullElementRegistry = new ArrayList<>();
        nullElementRegistry.add(null); // null element

        try {
            CaseInsensitiveMap.replaceRegistry(nullElementRegistry);
            fail("Expected NullPointerException when registry contains a null element");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
