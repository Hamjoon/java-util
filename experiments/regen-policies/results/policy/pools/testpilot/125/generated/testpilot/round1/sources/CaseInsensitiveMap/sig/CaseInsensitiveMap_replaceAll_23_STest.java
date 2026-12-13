package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_replaceAll_23_STest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys and a null value
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("kEyTwo", "value2");
        map.put("KEYTHREE", null);   // include a null value to verify handling

        // Act: replace all values using a BiFunction that incorporates the key
        BiFunction<? super String, ? super String, ? extends String> replacer = (k, v) -> {
            // if the original value is null, produce a placeholder; otherwise append the upper‑cased key
            return (v == null) ? "null-" + k.toUpperCase() : v + "_" + k.toUpperCase();
        };
        map.replaceAll(replacer);

        // Assert: size must stay the same
        assertEquals(3, map.size());

        // The map should still be case‑insensitive for look‑ups
        assertThat(map.get("keyone"),   is("value1_KEYONE"));
        assertThat(map.get("KEYONE"),   is("value1_KEYONE"));
        assertThat(map.get("KeYtWo"),   is("value2_KEYTWO"));
        assertThat(map.get("keythree"), is("null-KEYTHREE"));

        // The internal key objects should retain their original case (the map stores the first case seen)
        // Verify by iterating over entrySet
        for (CaseInsensitiveMap.Entry<String, String> e : map.entrySet()) {
            String originalKey = e.getKey();
            String storedValue = e.getValue();
            if (originalKey.equals("KeyOne")) {
                assertEquals("value1_KEYONE", storedValue);
            } else if (originalKey.equals("kEyTwo")) {
                assertEquals("value2_KEYTWO", storedValue);
            } else if (originalKey.equals("KEYTHREE")) {
                assertEquals("null-KEYTHREE", storedValue);
            } else {
                fail("Unexpected key in map: " + originalKey);
            }
        }
    }
}
