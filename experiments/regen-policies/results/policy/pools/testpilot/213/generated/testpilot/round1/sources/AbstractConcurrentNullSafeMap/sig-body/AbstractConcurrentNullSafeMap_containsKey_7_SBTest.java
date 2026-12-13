package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            // The abstract class expects an internal map; we initialise it here.
            {
                // The protected field 'internalMap' is declared in the abstract class.
                // Initialise it with a real ConcurrentHashMap via reflection.
                try {
                    java.lang.reflect.Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                    f.setAccessible(true);
                    f.set(this, new ConcurrentHashMap<>());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // Populate the map using the public API (which handles null‑key masking).
        map.put(null, 100);
        map.put("alpha", 200);

        // Verify that containsKey correctly reports presence of both a null key and a normal key.
        assertTrue("Map should contain the null key", map.containsKey(null));
        assertTrue("Map should contain the key \"alpha\"", map.containsKey("alpha"));

        // Verify that a missing key is reported as absent.
        assertFalse("Map should not contain the key \"beta\"", map.containsKey("beta"));
    }
}
