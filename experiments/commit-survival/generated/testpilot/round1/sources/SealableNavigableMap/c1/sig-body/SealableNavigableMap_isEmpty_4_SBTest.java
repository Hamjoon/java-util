package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created map must be empty.
        SealableNavigableMap<String, Integer> emptyMap = new SealableNavigableMap<>();
        assertTrue("A newly constructed SealableNavigableMap should be empty", emptyMap.isEmpty());

        // 2. After adding an entry the map must report non‑empty.
        emptyMap.put("one", 1);
        assertFalse("Map with a single entry should not be empty", emptyMap.isEmpty());

        // 3. Sealing the map must not change the result of isEmpty().
        emptyMap.seal();
        assertFalse("Sealed map that already contains entries must still report non‑empty", emptyMap.isEmpty());

        // 4. Removing the only entry (on an unsealed map) must make it empty again.
        SealableNavigableMap<String, Integer> removableMap = new SealableNavigableMap<>();
        removableMap.put("temp", 99);
        removableMap.remove("temp");
        assertTrue("Map should be empty after its sole entry is removed", removableMap.isEmpty());
    }
}
