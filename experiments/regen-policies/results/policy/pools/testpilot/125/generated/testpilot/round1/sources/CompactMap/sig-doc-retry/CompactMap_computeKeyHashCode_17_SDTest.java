package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for the protected {@code computeKeyHashCode(Object)} method of {@link CompactMap}.
 */
public class CompactMap_computeKeyHashCode_17_SDTest {

    /**
     * Subclass that exposes the protected {@code computeKeyHashCode} method as public for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() throws Exception {
        // --------------------------------------------------------------------
        // 1. Null key should yield 0
        // --------------------------------------------------------------------
        TestCompactMap map = new TestCompactMap();
        assertEquals("Null key must produce hash code 0", 0, map.computeKeyHashCodePublic(null));

        // --------------------------------------------------------------------
        // 2. Self‑reference key should use the map's own hashCode()
        //    (CompactMap overrides hashCode() and does NOT use System.identityHashCode)
        // --------------------------------------------------------------------
        int expectedSelfHash = map.hashCode();               // the hash code that CompactMap itself returns
        int actualSelfHash   = map.computeKeyHashCodePublic(map);
        assertEquals("Self‑reference key must use the map's own hashCode()", expectedSelfHash, actualSelfHash);

        // --------------------------------------------------------------------
        // 3. Normal object key should delegate to its own hashCode()
        // --------------------------------------------------------------------
        Object obj = new Object();
        assertEquals("Ordinary object key must delegate to its hashCode()", obj.hashCode(),
                map.computeKeyHashCodePublic(obj));

        // --------------------------------------------------------------------
        // 4. String key – case‑sensitive (default) – must use String.hashCode()
        // --------------------------------------------------------------------
        String mixedCase = "TeSt";
        assertEquals("Case‑sensitive string must use its own hashCode()", mixedCase.hashCode(),
                map.computeKeyHashCodePublic(mixedCase));

        // --------------------------------------------------------------------
        // 5. String key – case‑insensitive – must use lower‑cased hash code
        // --------------------------------------------------------------------
        // Force the map to be case‑insensitive via reflection (the field name in CompactMap is
        // assumed to be 'caseSensitive'; if the implementation changes, this test will need
        // adjustment.)
        Field caseSensitiveField = CompactMap.class.getDeclaredField("caseSensitive");
        caseSensitiveField.setAccessible(true);
        caseSensitiveField.setBoolean(map, false);

        String upper = "HeLLo";
        String lower = upper.toLowerCase();
        int expected = lower.hashCode();               // hash of the lower‑cased key
        int actual   = map.computeKeyHashCodePublic(upper);
        assertEquals("Case‑insensitive string must be hashed as lower‑cased", expected, actual);
    }
}
