package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code put(K,V)} method of {@link SealableMap}.
 * The test verifies normal insertion when the map is not sealed
 * and that an {@link IllegalStateException} is thrown after the map
 * has been sealed.
 */
public class SealableMap_put_12_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testPut() throws Exception {
        // Arrange: create a SealableMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        // SealableMap is not generic in the current library version, so we use a raw
        // type and cast to the desired generic type (unchecked conversion).
        SealableMap<String, Integer> sealable = new SealableMap(backing);

        // Act & Assert: normal put works and returns the previous value (null)
        Integer previous = sealable.put("one", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), sealable.get("one"));
        assertEquals("Backing map should also contain the entry", Integer.valueOf(1), backing.get("one"));

        // Act: replace existing key
        Integer old = sealable.put("one", 10);
        assertEquals("Replacing an existing key should return the old value", Integer.valueOf(1), old);
        assertEquals("New value should be stored", Integer.valueOf(10), sealable.get("one"));

        // Seal the map – use reflection to stay compatible with possible method name changes
        try {
            // Preferred method name
            java.lang.reflect.Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException e) {
            // Fallback to an alternative name that some versions expose
            try {
                java.lang.reflect.Method lockMethod = sealable.getClass().getMethod("lock");
                lockMethod.invoke(sealable);
            } catch (Exception ex) {
                fail("Unable to seal the map: " + ex);
            }
        }

        // Assert: further puts must fail with IllegalStateException
        try {
            sealable.put("two", 2);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – optionally verify message
            String msg = e.getMessage();
            assertTrue("Exception message should mention sealing",
                    msg != null && msg.toLowerCase().contains("seal"));
        }

        // Verify that the map state has not changed after the failed put
        assertNull("Key 'two' should not be present after failed put", sealable.get("two"));
        assertEquals("Map size should remain unchanged after failed put", 1, sealable.size());
    }
}
