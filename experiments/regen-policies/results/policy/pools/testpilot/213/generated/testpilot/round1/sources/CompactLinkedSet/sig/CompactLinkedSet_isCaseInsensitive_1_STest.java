package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactLinkedSet_isCaseInsensitive_1_STest {

    @Test
    public void testIsCaseInsensitive() {
        // Default construction – the set should be case‑sensitive, therefore
        // isCaseInsensitive() must return false.
        CompactLinkedSet<String> defaultSet = new CompactLinkedSet<>();
        assertFalse("A newly created CompactLinkedSet should not be case‑insensitive",
                defaultSet.isCaseInsensitive());

        // Some versions of CompactLinkedSet expose a protected constructor that
        // accepts a boolean flag indicating case‑insensitivity.  If such a
        // constructor exists we verify that the flag is honoured.
        try {
            java.lang.reflect.Constructor<CompactLinkedSet> ctor =
                    CompactLinkedSet.class.getDeclaredConstructor(boolean.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            CompactLinkedSet<String> ciSet = (CompactLinkedSet<String>) ctor.newInstance(true);
            assertTrue("A CompactLinkedSet created with the case‑insensitive flag must return true",
                    ciSet.isCaseInsensitive());
        } catch (NoSuchMethodException ignored) {
            // The constructor is not present in this library version – the test
            // still validates the default (case‑sensitive) behaviour.
        } catch (Exception e) {
            fail("Unexpected exception while constructing a case‑insensitive CompactLinkedSet: " + e);
        }
    }
}
