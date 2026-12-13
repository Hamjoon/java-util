package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_SDTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and seed it with a known entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // 1️⃣ Compute on an existing key using a different case.
        Integer newValue = map.compute("fOO", (k, v) -> {
            // The remapping function must receive the *original* key supplied to compute,
            // not the internal lower‑cased representation.
            assertEquals("fOO", k);
            // Existing value should be present.
            assertNotNull(v);
            assertEquals(Integer.valueOf(1), v);
            // Return a new value.
            return v + 1;
        });
        // Verify the returned value and that the map now contains the updated entry,
        // accessible via any case variation.
        assertEquals(Integer.valueOf(2), newValue);
        assertThat(map.get("FOO"), Matchers.equalTo(2));
        assertThat(map.get("foo"), Matchers.equalTo(2));

        // 2️⃣ Compute on a missing key – the remapping function receives null as the old value.
        Integer addedValue = map.compute("Bar", (k, v) -> {
            assertEquals("Bar", k);
            assertNull(v);
            return 10;
        });
        assertEquals(Integer.valueOf(10), addedValue);
        assertThat(map.get("bar"), Matchers.equalTo(10));

        // 3️⃣ Compute that returns null should remove the entry.
        Integer removed = map.compute("FOO", (k, v) -> {
            assertEquals("FOO", k);
            assertNotNull(v);
            return null; // signal removal
        });
        assertNull(removed);
        assertNull(map.get("foo"));
        assertNull(map.get("FOO"));
    }
}
