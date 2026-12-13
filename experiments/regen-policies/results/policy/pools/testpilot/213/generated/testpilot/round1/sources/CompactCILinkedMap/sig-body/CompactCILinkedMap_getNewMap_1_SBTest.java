package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCILinkedMap}.
 */
public class CompactCILinkedMap_getNewMap_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getNewMap()} method as public.
     */
    private static class TestMap<K, V> extends CompactCILinkedMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create a concrete instance of the test subclass.
        TestMap<String, String> map = new TestMap<>();

        // Act – obtain a fresh map via the protected method.
        Map<String, String> newMap = map.exposeGetNewMap();

        // Assert – the map is non‑null and initially empty.
        assertNotNull("The map returned by getNewMap() should not be null.", newMap);
        assertTrue("The map returned by getNewMap() should be empty.", newMap.isEmpty());

        // Assert – the concrete type is CaseInsensitiveMap.
        assertThat("The map should be an instance of CaseInsensitiveMap.",
                newMap, Matchers.instanceOf(CaseInsensitiveMap.class));

        // Assert – case‑insensitive key handling works as expected.
        newMap.put("Foo", "Bar");
        assertEquals("Case‑insensitive lookup should succeed.", "Bar", newMap.get("foo"));
        assertEquals("Map size should reflect the inserted entry.", 1, newMap.size());

        // Assert – the original CompactCILinkedMap remains unchanged.
        assertTrue("The original CompactCILinkedMap should still be empty.", map.isEmpty());
    }
}
