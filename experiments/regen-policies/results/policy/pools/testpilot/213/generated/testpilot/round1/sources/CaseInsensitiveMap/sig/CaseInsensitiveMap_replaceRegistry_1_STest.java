package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_replaceRegistry_1_STest {

    @Test
    public void testReplaceRegistry() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a custom registry entry
        // -----------------------------------------------------------------
        class MyMap<K, V> extends java.util.HashMap<K, V> {
            MyMap(int capacity) { super(capacity); }
        }

        Function<Integer, MyMap<?, ?>> factory = size -> new MyMap<>(size);
        Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> entry =
                new AbstractMap.SimpleEntry<>(MyMap.class, factory);

        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry = new ArrayList<>();
        newRegistry.add(entry);

        // -----------------------------------------------------------------
        // 2. Replace the internal registry via the public API
        // -----------------------------------------------------------------
        CaseInsensitiveMap.replaceRegistry(newRegistry);

        // -----------------------------------------------------------------
        // 3. Use reflection to obtain the private static field that holds the registry
        // -----------------------------------------------------------------
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("registry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> actualRegistry =
                (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        // -----------------------------------------------------------------
        // 4. Verify that the registry now contains exactly our entry
        // -----------------------------------------------------------------
        assertNotNull("Registry field should not be null", actualRegistry);
        assertEquals("Registry should contain exactly one entry after replacement", 1, actualRegistry.size());

        Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> actualEntry = actualRegistry.get(0);
        assertEquals("The stored class should be MyMap", MyMap.class, actualEntry.getKey());

        // -----------------------------------------------------------------
        // 5. Verify that the stored factory creates the expected map type
        // -----------------------------------------------------------------
        Function<Integer, ? extends Map<?, ?>> storedFactory = actualEntry.getValue();
        Map<?, ?> created = storedFactory.apply(10);
        assertTrue("Factory should produce an instance of MyMap", created instanceof MyMap);
        // The created map should have the requested initial capacity (approximate check)
        // HashMap does not expose capacity, but we can at least verify it is empty and mutable.
        assertTrue("Created map should be empty", created.isEmpty());
        created.put("key", "value");
        assertEquals("Map should contain the inserted entry", "value", created.get("key"));
    }
}
