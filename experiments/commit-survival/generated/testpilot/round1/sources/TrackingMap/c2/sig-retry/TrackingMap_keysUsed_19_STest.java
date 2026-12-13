package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.HashMap;

/**
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_STest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Act: access two of the keys using different map operations.
        // 'get' should mark the key as used.
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        // 'containsKey' should also mark the key as used.
        assertTrue(map.containsKey("beta"));
        // Do NOT touch "gamma" – it should not appear in the used‑keys set.

        // Retrieve the set of keys that have been used.
        Set<String> usedKeys = map.keysUsed();

        // Assert: the set contains exactly the keys we accessed.
        assertEquals("Exactly two keys should be reported as used", 2, usedKeys.size());
        assertThat("Used keys should be alpha and beta (order independent)",
                usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));
        // Ensure the untouched key is not present.
        assertFalse("Gamma should not be reported as used", usedKeys.contains("gamma"));
    }
}
