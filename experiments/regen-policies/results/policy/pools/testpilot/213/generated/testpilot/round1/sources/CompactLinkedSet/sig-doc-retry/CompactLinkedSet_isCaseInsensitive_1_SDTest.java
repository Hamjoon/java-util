package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactLinkedSet}.
 * The test runs from the same package, allowing direct access to the protected method.
 */
public class CompactLinkedSet_isCaseInsensitive_1_SDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // 1. Default construction – the current implementation is case‑insensitive.
        CompactLinkedSet<String> defaultSet = new CompactLinkedSet<>();
        assertTrue("A newly created CompactLinkedSet should be case‑insensitive",
                defaultSet.isCaseInsensitive());

        // 2. If a boolean constructor exists, verify that it respects the supplied flag.
        try {
            Constructor<CompactLinkedSet> ctor = CompactLinkedSet.class.getConstructor(boolean.class);
            @SuppressWarnings("unchecked")
            CompactLinkedSet<String> caseSensitive = ctor.newInstance(false);
            assertFalse("CompactLinkedSet created with 'false' should be case‑sensitive",
                    caseSensitive.isCaseInsensitive());

            @SuppressWarnings("unchecked")
            CompactLinkedSet<String> caseInsensitive = ctor.newInstance(true);
            assertTrue("CompactLinkedSet created with 'true' should be case‑insensitive",
                    caseInsensitive.isCaseInsensitive());
            return; // constructor exercised – no need for reflection fallback
        } catch (NoSuchMethodException ignored) {
            // No boolean constructor – fall back to reflection on the internal flag.
        }

        // 3. No boolean constructor – manipulate the internal flag via reflection.
        // The field name used by CompactLinkedSet for case‑insensitivity is assumed to be
        // 'caseInsensitive'. Adjust if the actual implementation differs.
        Field flagField = CompactLinkedSet.class.getDeclaredField("caseInsensitive");
        flagField.setAccessible(true);

        // a) Flip to false (case‑sensitive) and verify.
        flagField.set(defaultSet, Boolean.FALSE);
        assertFalse("After setting internal flag to false, isCaseInsensitive() should return false",
                defaultSet.isCaseInsensitive());

        // b) Flip back to true (case‑insensitive) and verify.
        flagField.set(defaultSet, Boolean.TRUE);
        assertTrue("After setting internal flag to true, isCaseInsensitive() should return true",
                defaultSet.isCaseInsensitive());
    }
}
