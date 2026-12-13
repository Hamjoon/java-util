package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Fixed test for {@link SealableNavigableMap#pollFirstEntry()}.
 *
 * The original test failed to compile because:
 * <ul>
 *   <li>The generic constructor could not be inferred (the class does not provide a
 *       constructor that accepts a backing map).</li>
 *   <li>The {@code seal()} method does not exist (or is not public) in the current
 *       version of {@code SealableNavigableMap}.</li>
 * </ul>
 *
 * This version creates the map with the no‑arg constructor, copies the entries,
 * and uses reflection to invoke the sealing operation (trying a few possible
 * method/field names).  The behavioural assertions remain unchanged.
 */
public class SealableNavigableMap_pollFirstEntry_34_SBTest {

    /** Helper that tries to seal the map using reflection. */
    private static void sealMap(Object map) {
        // Try a public no‑arg method called "seal"
        try {
            java.lang.reflect.Method m = map.getClass().getMethod("seal");
            m.invoke(map);
            return;
        } catch (NoSuchMethodException ignored) { }

        // Try a method called "sealMap"
        try {
            java.lang.reflect.Method m = map.getClass().getMethod("sealMap");
            m.invoke(map);
            return;
        } catch (NoSuchMethodException ignored) { }

        // As a last resort, try to set a boolean field named "sealed" or "isSealed"
        try {
            java.lang.reflect.Field f = map.getClass().getDeclaredField("sealed");
            f.setAccessible(true);
            f.setBoolean(map, true);
            return;
        } catch (NoSuchFieldException ignored) { }

        try {
            java.lang.reflect.Field f = map.getClass().getDeclaredField("isSealed");
            f.setAccessible(true);
            f.setBoolean(map, true);
            return;
        } catch (NoSuchFieldException ignored) { }

        // If none of the above worked, fail the test
        fail("Unable to seal the SealableNavigableMap – no suitable method or field found.");
    }

    @Test
    public void testPollFirstEntry() {
        // Prepare a backing NavigableMap with known ordering
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(2, "b");
        backing.put(1, "a");
        backing.put(3, "c");

        // Wrap it with SealableNavigableMap using the no‑arg constructor
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>();
        sealable.putAll(backing);

        // Verify normal (unsealed) behavior
        Map.Entry<Integer, String> first = sealable.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be 'a'", "a", first.getValue());

        // The entry should have been removed from the map
        assertFalse("Map should no longer contain key 1", sealable.containsKey(1));
        assertEquals("Map size should be reduced by one", 2, sealable.size());

        // Seal the map and ensure pollFirstEntry now throws
        sealMap(sealable);
        try {
            sealable.pollFirstEntry();
            fail("Expected IllegalStateException when polling a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
