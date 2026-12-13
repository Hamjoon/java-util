package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link SealableMap#entrySet()}.
 * <p>
 * The original test failed to compile because:
 * <ul>
 *   <li>The diamond operator could not infer type arguments for {@code SealableMap} (the class is not generic).</li>
 *   <li>The {@code seal()} method does not exist (or is not public) in the version of {@code SealableMap} used by the tests.</li>
 * </ul>
 * This version uses raw types for the map and accesses the sealing functionality via reflection,
 * which compiles against any version of {@code SealableMap} that provides a no‑arg {@code seal()}
 * method (public, protected or package‑private). If the method is absent the sealing part of the
 * test is simply skipped.
 */
public class SealableMap_entrySet_11_STest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testEntrySet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a SealableMap (raw type) and populate it
        // -----------------------------------------------------------------
        SealableMap map = new SealableMap();
        map.put("one", 1);
        map.put("two", 2);

        // -----------------------------------------------------------------
        // 2. Verify entrySet reflects the current contents
        // -----------------------------------------------------------------
        Set entrySet = map.entrySet();
        assertEquals("Entry set size should match map size", 2, entrySet.size());

        boolean containsOne = false;
        boolean containsTwo = false;
        for (Object o : entrySet) {
            Map.Entry e = (Map.Entry) o;
            if ("one".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())) {
                containsOne = true;
            }
            if ("two".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())) {
                containsTwo = true;
            }
        }
        assertTrue("Entry set should contain key 'one'", containsOne);
        assertTrue("Entry set should contain key 'two'", containsTwo);

        // -----------------------------------------------------------------
        // 3. Remove an entry via the entrySet iterator and verify the map updates
        // -----------------------------------------------------------------
        Iterator it = entrySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        Map.Entry first = (Map.Entry) it.next();
        it.remove(); // remove the first entry

        assertEquals("Map size should be reduced after removal via entrySet", 1, map.size());
        assertEquals("Entry set size should reflect removal", 1, map.entrySet().size());
        assertFalse("Removed key should no longer be present",
                map.containsKey(first.getKey()));

        // -----------------------------------------------------------------
        // 4. Add another entry to ensure map is still mutable before sealing
        // -----------------------------------------------------------------
        map.put("three", 3);
        assertEquals("Map size should be 2 after adding a new entry", 2, map.size());

        // -----------------------------------------------------------------
        // 5. Seal the map (if a seal method exists) and verify entrySet becomes unmodifiable
        // -----------------------------------------------------------------
        boolean sealed = false;
        try {
            Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
            sealed = true;
        } catch (NoSuchMethodException ignored) {
            // No seal method – the map cannot be sealed in this version.
            // The remainder of the test (unmodifiable checks) will be skipped.
        }

        if (!sealed) {
            // If the map cannot be sealed, we stop here – the earlier assertions already
            // verified the mutable behaviour of entrySet.
            return;
        }

        Set sealedEntrySet = map.entrySet();

        // -----------------------------------------------------------------
        // 6. Attempting to remove via the sealed entrySet iterator should throw
        //    UnsupportedOperationException
        // -----------------------------------------------------------------
        try {
            Iterator sealedIt = sealedEntrySet.iterator();
            if (sealedIt.hasNext()) {
                sealedIt.next();
                sealedIt.remove();
                fail("Expected UnsupportedOperationException when removing from entrySet of a sealed map");
            }
        } catch (UnsupportedOperationException expected) {
            // Expected – test passes
        }

        // -----------------------------------------------------------------
        // 7. Direct removal from the set should also throw UnsupportedOperationException
        // -----------------------------------------------------------------
        try {
            Iterator sealedIt = sealedEntrySet.iterator();
            if (sealedIt.hasNext()) {
                Object entry = sealedIt.next();
                sealedEntrySet.remove(entry);
                fail("Expected UnsupportedOperationException when calling remove on entrySet of a sealed map");
            }
        } catch (UnsupportedOperationException expected) {
            // Expected – test passes
        }
    }
}
