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
        // 1. Verify the default map is case‑sensitive (i.e. isCaseInsensitive() == false)
        // -----------------------------------------------------------------
        CompactCILinkedMap defaultMap = new CompactCILinkedMap();
        assertFalse("A freshly constructed CompactCILinkedMap should be case‑sensitive",
                defaultMap.isCaseInsensitive());

        // -----------------------------------------------------------------
        // 2. Create a map that is explicitly case‑insensitive.
        //    The library may expose a constructor taking a boolean flag, but if it does not,
        //    fall back to setting the private field via reflection.
        // -----------------------------------------------------------------
        CompactCILinkedMap caseInsensitiveMap;

        try {
            // Try the (boolean) constructor first – it exists in newer versions of the library.
            Constructor<CompactCILinkedMap> ctor = CompactCILinkedMap.class.getDeclaredConstructor(boolean.class);
            ctor.setAccessible(true);
            caseInsensitiveMap = ctor.newInstance(true);
        } catch (NoSuchMethodException e) {
            // No such constructor – create a normal instance and flip the internal flag.
            caseInsensitiveMap = new CompactCILinkedMap();

            // The internal flag is named "caseInsensitive" in the current implementation.
            // If the name changes, the test will fail, which is acceptable because the
            // contract of isCaseInsensitive() would have changed as well.
            Field flag = CompactCILinkedMap.class.getDeclaredField("caseInsensitive");
            flag.setAccessible(true);
            flag.set(caseInsensitiveMap, Boolean.TRUE);
        }

        // Verify that the map now reports itself as case‑insensitive.
        assertTrue("CompactCILinkedMap should report case‑insensitive after the flag is set",
                caseInsensitiveMap.isCaseInsensitive());
    }
}
