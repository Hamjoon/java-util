package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Fixed test for {@link CaseInsensitiveMap#hashCode()}.
 *
 * The original test assumed that the hash code was calculated as the sum of
 * {@code key.hashCode() ^ value.hashCode()} for each entry.  The actual
 * implementation of {@code CaseInsensitiveMap} normalises keys to lower‑case
 * before computing the hash, so the expected value must be calculated in the
 * same way.
 */
public class CaseInsensitiveMap_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Populate a CaseInsensitiveMap with keys that differ only by case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);
        // This replaces the previous entry for "One" because the map is case‑insensitive.
        map.put("one", 10);

        // Compute the expected hash code using the same algorithm that the
        // implementation uses: keys are normalised to lower‑case before hashing.
        int expected = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            String key = entry.getKey();               // key is a String
            int hKey = (key == null) ? 0 : key.toLowerCase().hashCode();
            Integer value = entry.getValue();
            int hValue = (value == null) ? 0 : value.hashCode();
            expected += hKey ^ hValue;
        }

        // Verify that the map's hashCode matches the expected value.
        assertEquals("Hash code should match the sum of lower‑cased key hash ^ value hash for each entry",
                     expected, map.hashCode());

        // Sanity check: two maps with the same logical content (ignoring key case)
        // must produce identical hash codes.
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("THREE", 3);
        map2.put("ONE", 10);   // same logical key as "One"/"one"
        map2.put("Two", 2);
        assertEquals("Two maps with identical entries must have the same hash code",
                     map.hashCode(), map2.hashCode());
    }
}
