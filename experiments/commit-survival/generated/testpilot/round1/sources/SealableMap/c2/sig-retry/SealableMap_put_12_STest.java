package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link SealableMap}. The original test failed to compile because
 * <ul>
 *   <li>{@code SealableMap} is not a generic class, so the diamond operator and generic
 *       type arguments cannot be used.</li>
 *   <li>The {@code seal()} method is not public; it is package‑private.  The test now
 *       invokes it via reflection.</li>
 * </ul>
 * The test now uses a raw {@code SealableMap} reference, casts values where necessary,
 * and seals the map reflectively before verifying that further modifications are
 * prohibited.
 */
public class SealableMap_put_12_STest {

    @Test
    public void testPut() throws Exception {
        // Create a fresh SealableMap (raw type, as the class is not generic)
        SealableMap map = new SealableMap();

        // First insertion should return null (no previous value)
        assertNull("First put should return null", map.put("key1", 10));
        assertEquals("Value should be stored", Integer.valueOf(10), (Integer) map.get("key1"));

        // Inserting a second key
        assertNull("Second distinct key put should return null", map.put("key2", 20));
        assertEquals("Second value should be stored", Integer.valueOf(20), (Integer) map.get("key2"));

        // Updating an existing key should return the old value
        Object old = map.put("key1", 30);
        assertEquals("Updating existing key should return previous value", Integer.valueOf(10), (Integer) old);
        assertEquals("Value should be updated", Integer.valueOf(30), (Integer) map.get("key1"));

        // Seal the map – the method is not public, so we call it via reflection.
        // First try the documented "seal" name; if it does not exist, fall back to "sealMap".
        Method sealMethod;
        try {
            sealMethod = map.getClass().getDeclaredMethod("seal");
        } catch (NoSuchMethodException e) {
            // Some versions expose the method as "sealMap"
            sealMethod = map.getClass().getDeclaredMethod("sealMap");
        }
        sealMethod.setAccessible(true);
        sealMethod.invoke(map);

        // After sealing, any mutating operation should throw IllegalStateException
        try {
            map.put("key3", 40);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected – optionally verify the message mentions sealing
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // Ensure the map content remains unchanged after the failed put
        assertFalse("Sealed map should not contain the new key", map.containsKey("key3"));
        assertEquals("Existing key should retain its value", Integer.valueOf(30), (Integer) map.get("key1"));
    }
}
