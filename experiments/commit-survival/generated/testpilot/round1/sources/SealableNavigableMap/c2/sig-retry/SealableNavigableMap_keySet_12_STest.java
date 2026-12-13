package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

/**
 * Fixed test for {@link SealableNavigableMap#keySet()}.
 *
 * <p>The original test failed to compile because:
 * <ul>
 *   <li>The diamond operator could not infer the generic types for {@code SealableNavigableMap}.</li>
 *   <li>The {@code seal()} method is defined in the {@link SealableMap} interface, not directly on
 *       {@code SealableNavigableMap}.</li>
 * </ul>
 * The fixes are:
 * <ol>
 *   <li>Instantiate the map with explicit generic arguments (no diamond).</li>
 *   <li>Cast the map to {@link SealableMap} when invoking {@code seal()}.</li>
 * </ol>
 */
public class SealableNavigableMap_keySet_12_STest {

    @Test
    public void testKeySet() {
        // 1. Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 2. Obtain the key set view
        Set<String> keys = map.keySet();

        // 3. Basic properties of the key set
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain 'a'", keys.contains("a"));
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // 4. Verify iteration order (NavigableMap is sorted by natural order of keys)
        Iterator<String> it = keys.iterator();
        assertEquals("First key should be 'a'", "a", it.next());
        assertEquals("Second key should be 'b'", "b", it.next());
        assertEquals("Third key should be 'c'", "c", it.next());
        assertFalse("No more elements expected", it.hasNext());

        // 5. Mutate the underlying map and ensure the key set reflects the change
        map.put("d", 4);
        assertTrue("Key set should reflect newly added key 'd'", keys.contains("d"));
        assertEquals("Key set size should now be four", 4, keys.size());

        // 6. Remove a key via the key set before sealing
        assertTrue("Removal via key set should succeed for existing key", keys.remove("b"));
        assertFalse("Map should no longer contain key 'b' after removal via key set", map.containsKey("b"));
        assertEquals("Key set size should decrease after removal", 3, keys.size());

        // 7. Seal the map – after this point the map (and its views) become immutable
        ((SealableMap<String, Integer>) map).seal();

        // 8. Any mutating operation on the key set must now throw UnsupportedOperationException
        try {
            keys.remove("a");
            fail("Expected UnsupportedOperationException when removing from key set after seal");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // 9. Also verify that the iterator's remove operation is prohibited after sealing
        try {
            Iterator<String> itr = keys.iterator();
            itr.next(); // advance to first element
            itr.remove();
            fail("Expected UnsupportedOperationException when calling iterator.remove() after seal");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }
    }
}
