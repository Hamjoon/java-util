package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

/**
 * Tests the {@code compute(K, BiFunction<? super K, ? super V, ? extends V>)} method of
 * {@link CaseInsensitiveMap}. The test verifies:
 * <ul>
 *   <li>Case‑insensitive key handling – a different case of an existing key updates the same entry.</li>
 *   <li>The {@code BiFunction} receives the *original* key supplied to {@code compute}, not the normalized key.</li>
 *   <li>Insertion of a new mapping when the key is absent.</li>
 *   <li>Correct handling of existing {@code null} values.</li>
 * </ul>
 */
public class CaseInsensitiveMap_compute_16_SBUTest {

    @Test
    public void testCompute() {
        // Create a fresh map – it normalises keys to lower‑case internally.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // --------------------------------------------------------------------
        // 1. Existing key, different case – BiFunction should receive the original key.
        // --------------------------------------------------------------------
        map.put("Key", 1);
        final String[] capturedKey = new String[1]; // holder for the key seen by the BiFunction

        Integer result1 = map.compute("kEy", (k, v) -> {
            capturedKey[0] = k;          // capture the key argument
            return v + 1;                // increment the existing value
        });

        assertEquals("BiFunction must receive the original key supplied to compute",
                     "kEy", capturedKey[0]);
        assertEquals("Result of compute should be the incremented value", Integer.valueOf(2), result1);
        assertEquals("Map must now contain the updated value (case‑insensitive get)",
                     Integer.valueOf(2), map.get("KEY"));

        // --------------------------------------------------------------------
        // 2. Absent key – compute should insert a new mapping.
        // --------------------------------------------------------------------
        Integer result2 = map.compute("NewKey", (k, v) -> {
            assertNull("Value for a missing key must be null", v);
            return 5;                     // create a new entry
        });

        assertEquals("Result of compute for a missing key should be the value returned by the function",
                     Integer.valueOf(5), result2);
        assertEquals("Map must now contain the newly inserted entry (case‑insensitive get)",
                     Integer.valueOf(5), map.get("newkey"));

        // --------------------------------------------------------------------
        // 3. Existing key with a null value – compute must receive null and replace it.
        // --------------------------------------------------------------------
        map.put("NullKey", null);
        Integer result3 = map.compute("nullkey", (k, v) -> {
            assertNull("Existing value is null", v);
            return 10;                    // replace null with a concrete value
        });

        assertEquals("Result should be the value supplied by the BiFunction", Integer.valueOf(10), result3);
        assertEquals("Map must now hold the replaced value (case‑insensitive get)",
                     Integer.valueOf(10), map.get("NULLKEY"));
    }
}
