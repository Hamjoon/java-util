package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a map with mixed‑case String keys, a non‑String key and a null key
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("AnotherKey", "value2");
        map.put(123, "intValue");
        map.put(null, "nullValue");

        // Act & Assert: case‑insensitive look‑ups for String keys
        assertThat(map.containsKey("keyone"), Matchers.is(true));
        assertThat(map.containsKey("KEYONE"), Matchers.is(true));
        assertThat(map.containsKey("KeyOne"), Matchers.is(true));

        // Act & Assert: different String key, also case‑insensitive
        assertThat(map.containsKey("anotherkey"), Matchers.is(true));
        assertThat(map.containsKey("ANOTHERKEY"), Matchers.is(true));

        // Act & Assert: non‑String key (Integer) should be looked up exactly
        assertThat(map.containsKey(123), Matchers.is(true));
        assertThat(map.containsKey(456), Matchers.is(false));

        // Act & Assert: null key handling – should delegate to the underlying map
        assertThat(map.containsKey(null), Matchers.is(true));
        assertThat(map.containsKey("nonexistent"), Matchers.is(false));
    }
}
