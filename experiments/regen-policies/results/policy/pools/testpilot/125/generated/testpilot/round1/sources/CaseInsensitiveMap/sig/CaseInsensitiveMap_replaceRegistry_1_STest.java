package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;
import java.lang.reflect.Field;
import java.util.AbstractMap;

/**
 * Tests for {@link CaseInsensitiveMap#replaceRegistry(List)}.
 */
public class CaseInsensitiveMap_replaceRegistry_1_STest {

    @Test
    public void testReplaceRegistry() throws Exception {
        // --------------------------------------------------------------------
        // 1. Capture the original (private static) registry so we can restore it
        // --------------------------------------------------------------------
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("registry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> originalRegistry =
                (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        // --------------------------------------------------------------------
        // 2. Build a brand‑new registry containing a single custom entry
        // --------------------------------------------------------------------
        Function<Integer, Map<String, String>> mapFactory = size -> new HashMap<>(size);
        Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> customEntry =
                new AbstractMap.SimpleEntry<>(String.class, mapFactory);
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry = new ArrayList<>();
        newRegistry.add(customEntry);

        // --------------------------------------------------------------------
        // 3. Replace the internal registry with the new one
        // --------------------------------------------------------------------
        CaseInsensitiveMap.replaceRegistry(newRegistry);

        // --------------------------------------------------------------------
        // 4. Verify that the internal registry now reflects exactly the new list
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> afterReplace =
                (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        assertEquals("Registry should contain exactly one entry after replacement", 1, afterReplace.size());

        Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> retrieved = afterReplace.get(0);
        assertEquals("Key of the registry entry should be String.class", String.class, retrieved.getKey());
        assertSame("Factory function should be the same instance supplied", mapFactory, retrieved.getValue());

        // --------------------------------------------------------------------
        // 5. Clean up – restore the original registry so other tests are unaffected
        // --------------------------------------------------------------------
        CaseInsensitiveMap.replaceRegistry(originalRegistry);
    }
}
