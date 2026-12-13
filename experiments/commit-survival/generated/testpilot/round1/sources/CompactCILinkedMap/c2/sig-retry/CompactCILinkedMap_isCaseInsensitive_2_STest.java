package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the default map is case‑insensitive (i.e. isCaseInsensitive() == true)
        // -----------------------------------------------------------------
        CompactCILinkedMap defaultMap = new CompactCILinkedMap();
        assertTrue("A freshly constructed CompactCILinkedMap should be case‑insensitive",
                defaultMap.isCaseInsensitive());

        // -----------------------------------------------------------------
        // 2. Create a map that is explicitly case‑sensitive.
        //    The library may expose a constructor taking a boolean flag, but if it does not,
        //    fall back to setting the private field via reflection.
        // -----------------------------------------------------------------
        CompactCILinkedMap caseSensitiveMap;

        try {
            // Try the (boolean) constructor first – it exists in newer versions of the library.
            // Passing 'false' should create a case‑sensitive map.
            Constructor<CompactCILinkedMap> ctor = CompactCILinkedMap.class.getDeclaredConstructor(boolean.class);
            ctor.setAccessible(true);
            caseSensitiveMap = ctor.newInstance(false);
        } catch (NoSuchMethodException e) {
            // No such constructor – create a normal instance and flip the internal flag.
            caseSensitiveMap = new CompactCILinkedMap();

            // The internal flag is named "caseInsensitive" in the current implementation.
            // Setting it to false makes the map case‑sensitive.
            Field flag = CompactCILinkedMap.class.getDeclaredField("caseInsensitive");
            flag.setAccessible(true);
            flag.set(caseSensitiveMap, Boolean.FALSE);
        }

        // Verify that the map now reports itself as case‑sensitive.
        assertFalse("CompactCILinkedMap should report case‑sensitive after the flag is cleared",
                caseSensitiveMap.isCaseInsensitive());
    }
}
