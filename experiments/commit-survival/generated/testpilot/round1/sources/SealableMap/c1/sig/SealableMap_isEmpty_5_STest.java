package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SealableMap#isEmpty()}.
 */
public class SealableMap_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created SealableMap must be empty.
        SealableMap<String, Integer> map = new SealableMap<>();
        assertTrue("A new SealableMap should be empty", map.isEmpty());

        // 2. After adding an entry it must no longer be empty.
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // 3. Removing the entry returns the map to the empty state.
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // 4. Adding an entry and then sealing the map must still report non‑empty.
        map.put("two", 2);
        // Seal the map if the API provides a seal operation; ignore if not present.
        try {
            map.seal();
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // The seal operation is optional for this test – we only care about isEmpty().
        }
        assertFalse("Sealed map with an entry should not be empty", map.isEmpty());

        // 5. Even after a failed mutation (e.g., clear on a sealed map) the emptiness state must stay correct.
        try {
            map.clear(); // should throw if the map is sealed
            fail("Clearing a sealed map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour – map remains unchanged.
        }
        assertFalse("Map should still not be empty after a failed clear operation", map.isEmpty());
    }
}
