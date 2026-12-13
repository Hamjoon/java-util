package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for the protected copy(Map<K,V>, Map<K,V>) method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_copy_5_SBTest {

    /**
     * Helper subclass that exposes the protected copy method as public for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> copyPublic(Map<K, V> source, Map<K, V> dest) {
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        // 1. Source map is empty – copy should return the original destination unchanged.
        Map<String, Integer> emptySource = new HashMap<>();
        CaseInsensitiveMap<String, Integer> destEmpty = new CaseInsensitiveMap<>();
        destEmpty.put("ExistingKey", 1);
        Map<String, Integer> resultEmpty = new TestableCaseInsensitiveMap<String, Integer>()
                .copyPublic(emptySource, destEmpty);
        assertSame("When source is empty, the same destination map should be returned", destEmpty, resultEmpty);
        assertEquals("Destination map should retain its original entry", 1, destEmpty.size());
        assertEquals(Integer.valueOf(1), destEmpty.get("ExistingKey"));

        // 2. Source is a regular map – keys must be normalized via convertKey().
        Map<String, Integer> regularSource = new HashMap<>();
        regularSource.put("KeyOne", 10);
        regularSource.put("KEYTWO", 20);
        CaseInsensitiveMap<String, Integer> destFromRegular = new CaseInsensitiveMap<>();
        new TestableCaseInsensitiveMap<String, Integer>()
                .copyPublic(regularSource, destFromRegular);
        assertEquals("Two entries should have been copied", 2, destFromRegular.size());
        // Keys are case‑insensitive, so any case works for lookup.
        assertEquals(Integer.valueOf(10), destFromRegular.get("keyone"));
        assertEquals(Integer.valueOf(20), destFromRegular.get("keytwo"));
        assertEquals(Integer.valueOf(10), destFromRegular.get("KEYONE"));
        assertEquals(Integer.valueOf(20), destFromRegular.get("KeyTwo"));

        // 3. Source is itself a CaseInsensitiveMap – internal map should be copied directly.
        CaseInsensitiveMap<String, Integer> ciSource = new CaseInsensitiveMap<>();
        ciSource.put("MixedCase", 30);
        ciSource.put("ANOTHER", 40);
        CaseInsensitiveMap<String, Integer> destFromCI = new CaseInsensitiveMap<>();
        new TestableCaseInsensitiveMap<String, Integer>()
                .copyPublic(ciSource, destFromCI);
        assertEquals("Two entries should have been copied from another CaseInsensitiveMap", 2, destFromCI.size());
        assertEquals(Integer.valueOf(30), destFromCI.get("mixedcase"));
        assertEquals(Integer.valueOf(40), destFromCI.get("another"));
        // Verify case‑insensitivity of the resulting map.
        assertEquals(Integer.valueOf(30), destFromCI.get("MIXEDCASE"));
        assertEquals(Integer.valueOf(40), destFromCI.get("another"));
    }
}
