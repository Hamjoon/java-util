package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedSet_isCaseInsensitive_1_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // The current implementation creates a case‑insensitive set by default.
        CompactCILinkedSet defaultSet = new CompactCILinkedSet();
        assertTrue("Default CompactCILinkedSet should be case‑insensitive", defaultSet.isCaseInsensitive());

        // Try to force a case‑sensitive state via reflection (the internal flag is named
        // 'caseInsensitive' in the current implementation). If the field does not exist,
        // fall back to a constructor that accepts a boolean flag.
        boolean tested = false;

        // 1) Attempt to set the private field directly to false
        try {
            java.lang.reflect.Field ciField = CompactCILinkedSet.class.getDeclaredField("caseInsensitive");
            ciField.setAccessible(true);
            ciField.set(defaultSet, Boolean.FALSE);
            assertFalse("After clearing internal flag, isCaseInsensitive() should return false", defaultSet.isCaseInsensitive());
            tested = true;
        } catch (NoSuchFieldException ignored) {
            // Field not present – try the constructor approach
        }

        // 2) If the field approach failed, try a constructor that takes a boolean (false)
        if (!tested) {
            try {
                java.lang.reflect.Constructor<CompactCILinkedSet> ctor =
                        CompactCILinkedSet.class.getDeclaredConstructor(boolean.class);
                ctor.setAccessible(true);
                CompactCILinkedSet ciSet = ctor.newInstance(false);
                assertFalse("Constructor with false should produce a case‑sensitive set", ciSet.isCaseInsensitive());
                tested = true;
            } catch (NoSuchMethodException ignored) {
                // No such constructor – nothing more we can do
            }
        }

        // 3) If neither reflection path worked, at least verify the default behavior again
        if (!tested) {
            // The library version does not expose a way to create a case‑sensitive set;
            // the test therefore confirms that the default is case‑insensitive.
            assertTrue("Unable to create a case‑sensitive instance; default remains true", defaultSet.isCaseInsensitive());
        }
    }
}
