package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code putAll} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the source map are copied.</li>
 *   <li>Null keys are accepted and can be retrieved via the public {@code get} method.</li>
 *   <li>Null values are stored and retrieved correctly.</li>
 *   <li>The map size reflects the number of distinct entries supplied.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_putAll_12_SBTest {

    /**
     * Concrete subclass of {@link AbstractConcurrentNullSafeMap} used for testing.
     * The class does not add any extra behaviour – it simply inherits the
     * implementation under test.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        // No‑arg constructor – supply a default internal concurrent map to the superclass.
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // Arrange – create a map with normal, null‑key and null‑value entries
        // -----------------------------------------------------------------
        Map<String, String> source = new HashMap<>();
        source.put("alpha", "A");
        source.put(null, "nullKeyValue");
        source.put("nullValueKey", null);

        TestMap map = new TestMap();

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        map.putAll(source);

        // -----------------------------------------------------------------
        // Assert – verify that the map reflects the source contents
        // -----------------------------------------------------------------
        // 1. All non‑null entries are present
        assertEquals("A", map.get("alpha"));

        // 2. Null key is accepted and can be retrieved
        assertEquals("nullKeyValue", map.get(null));

        // 3. Null value is stored and retrieved as null
        assertNull(map.get("nullValueKey"));

        // 4. The size matches the number of distinct entries supplied
        assertEquals(source.size(), map.size());

        // 5. The map's entrySet contains exactly the same number of entries
        assertEquals(source.size(), map.entrySet().size());
    }
}
