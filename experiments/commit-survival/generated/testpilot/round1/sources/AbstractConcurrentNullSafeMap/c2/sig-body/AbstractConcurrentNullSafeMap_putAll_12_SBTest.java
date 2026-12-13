package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code putAll} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_putAll_12_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The protected constructor of AbstractConcurrentNullSafeMap accepts the backing map.
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testPutAll() {
        // Arrange – create the map under test and a source map containing
        // a normal entry, a null key and a null value.
        TestMap map = new TestMap();

        Map<String, String> source = new HashMap<>();
        source.put("a", "1");          // regular entry
        source.put(null, "nullKey");   // null key
        source.put("b", null);         // null value

        // Act – invoke the method under test.
        map.putAll(source);

        // Assert – verify that all entries are present and that null handling works.
        assertEquals("1", map.get("a"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("b"));

        // The map should contain exactly three entries (nulls are stored using the internal sentinel).
        assertEquals(3, map.size());
    }
}
