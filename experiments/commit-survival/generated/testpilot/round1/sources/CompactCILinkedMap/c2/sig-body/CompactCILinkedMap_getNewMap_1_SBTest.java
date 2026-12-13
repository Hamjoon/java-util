package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCILinkedMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactCILinkedMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() throws Exception {
        // Arrange – create an instance of the testable subclass
        TestableCompactCILinkedMap<String, Integer> map = new TestableCompactCILinkedMap<>();

        // Act – obtain the new map via the exposed method
        Map<String, Integer> newMap = map.exposeGetNewMap();

        // Assert – the map is not null
        assertNotNull("getNewMap() should not return null", newMap);

        // Assert – the concrete class should be the CaseInsensitiveMap used by the library
        // (We avoid a direct import to keep the test independent of the internal class name.)
        String simpleName = newMap.getClass().getSimpleName();
        assertThat("Returned map should be a CaseInsensitiveMap", simpleName,
                Matchers.equalTo("CaseInsensitiveMap"));

        // Assert – the map is case‑insensitive in practice
        newMap.put("TeStKeY", 123);
        assertEquals("Lookup should be case‑insensitive (lowercase)", Integer.valueOf(123), newMap.get("testkey"));
        assertEquals("Lookup should be case‑insensitive (uppercase)", Integer.valueOf(123), newMap.get("TESTKEY"));
        assertEquals("Lookup should be case‑insensitive (mixed)", Integer.valueOf(123), newMap.get("TeStKeY"));

        // Optional deeper check: the backing map inside CaseInsensitiveMap should be a LinkedHashMap.
        // The internal field name in the library is typically "map". Use reflection to verify.
        Field backingMapField = newMap.getClass().getDeclaredField("map");
        backingMapField.setAccessible(true);
        Object backingMap = backingMapField.get(newMap);
        assertTrue("Backing map should be a LinkedHashMap",
                backingMap instanceof LinkedHashMap);
    }
}
