package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#get(Object)}.
 */
public class SealableMap_get_8_SBTest {

    @Test
    public void testGet() {
        // Arrange: create a mutable backing map and wrap it with SealableMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        SealableMap<String, Integer> sealable = new SealableMap<>(backing);

        // Act & Assert: normal look‑ups before sealing
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertNull(sealable.get("three")); // key not present

        // Seal the map – get should still work after sealing
        sealable.seal();

        // Act & Assert: look‑ups after sealing
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertNull(sealable.get("three"));
    }
}
