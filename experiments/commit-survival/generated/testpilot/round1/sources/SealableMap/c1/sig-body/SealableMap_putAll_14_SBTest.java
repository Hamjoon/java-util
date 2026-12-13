package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@code putAll} method of {@link SealableMap}.
 */
public class SealableMap_putAll_14_SBTest {

    @Test
    public void testPutAll() {
        // --------------------------------------------------------------------
        // 1) Normal operation – map is not sealed
        // --------------------------------------------------------------------
        SealableMap<String, Integer> sealable = new SealableMap<>();

        // Prepare a source map with a few entries
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Call putAll and verify that all entries are present
        sealable.putAll(source);
        assertEquals("Map should contain three entries after putAll", 3, sealable.size());
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertEquals(Integer.valueOf(3), sealable.get("three"));

        // --------------------------------------------------------------------
        // 2) Illegal operation – map is sealed
        // --------------------------------------------------------------------
        // Seal the map (the actual method name in SealableMap is `seal()`)
        sealable.seal();

        // Prepare another source map
        Map<String, Integer> anotherSource = new HashMap<>();
        anotherSource.put("four", 4);

        try {
            sealable.putAll(anotherSource);
            fail("Expected IllegalStateException when calling putAll on a sealed SealableMap");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message mentions sealing (optional)
            String msg = e.getMessage();
            assertTrue("Exception message should mention sealed map",
                    msg == null || msg.toLowerCase().contains("sealed"));
        }

        // Ensure that the map content has not changed after the failed putAll
        assertEquals("Map size should remain unchanged after failed putAll", 3, sealable.size());
        assertNull("Key 'four' should not have been added", sealable.get("four"));
    }
}
