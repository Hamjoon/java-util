package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for the protected {@code computeKeyHashCode(Object)} method of {@link CompactMap}.
 */
public class CompactMap_computeKeyHashCode_18_SDTest {

    /**
     * Subclass that exposes the protected {@code computeKeyHashCode} method as public for testing.
     */
    private static class TestCompactMap extends CompactMap {
        public TestCompactMap() {
            super();
        }

        public int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() throws Exception {
        TestCompactMap map = new TestCompactMap();

        // 1. Null key should yield 0
        assertEquals("Null key should return 0", 0, map.computeKeyHashCodePublic(null));

        // 2. Normal object (Integer) should return its hashCode()
        Integer intKey = 42;
        assertEquals("Integer key should return its hashCode()", intKey.hashCode(),
                map.computeKeyHashCodePublic(intKey));

        // 3. Self‑referential key should return the map's own hashCode()
        // CompactMap does not treat the map itself specially; it simply uses the object's hashCode().
        assertEquals("Self‑referential key should return the map's hashCode()",
                map.hashCode(), map.computeKeyHashCodePublic(map));

        // 4. String key when map is case‑sensitive (default) should use the string's hashCode()
        String mixedCase = "TeSt";
        assertEquals("Case‑sensitive map should use original string hashCode",
                mixedCase.hashCode(), map.computeKeyHashCodePublic(mixedCase));

        // 5. String key when map is case‑insensitive should use lower‑cased hashCode()
        // Use reflection to flip the private 'caseSensitive' flag to false.
        Field caseSensitiveField = CompactMap.class.getDeclaredField("caseSensitive");
        caseSensitiveField.setAccessible(true);
        caseSensitiveField.setBoolean(map, false);

        // After toggling, the same mixed‑case string should hash as its lower‑cased form.
        assertEquals("Case‑insensitive map should hash lower‑cased string",
                mixedCase.toLowerCase().hashCode(),
                map.computeKeyHashCodePublic(mixedCase));
    }
}
