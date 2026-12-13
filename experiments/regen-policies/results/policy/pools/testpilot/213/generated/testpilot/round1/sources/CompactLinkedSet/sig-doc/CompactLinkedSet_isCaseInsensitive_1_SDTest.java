package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactLinkedSet}.
 * The test is performed from the same package, allowing direct access to the protected method.
 */
public class CompactLinkedSet_isCaseInsensitive_1_SDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // 1. Default construction – should be case‑sensitive (i.e., false)
        CompactLinkedSet<String> defaultSet = new CompactLinkedSet<>();
        assertFalse("A newly created CompactLinkedSet should be case‑sensitive",
                defaultSet.isCaseInsensitive());

        // 2. Try to create a case‑insensitive set via a boolean constructor, if it exists
        boolean createdViaConstructor = false;
        try {
            Constructor<CompactLinkedSet> ctor = CompactLinkedSet.class.getConstructor(boolean.class);
            @SuppressWarnings("unchecked")
            CompactLinkedSet<String> ciSet = ctor.newInstance(true);
            assertTrue("CompactLinkedSet created with 'true' should be case‑insensitive",
                    ciSet.isCaseInsensitive());
            createdViaConstructor = true;
        } catch (NoSuchMethodException ignored) {
            // Constructor not present – fall back to reflection on the internal flag
        }

        // 3. If the boolean constructor does not exist, flip the internal flag via reflection
        if (!createdViaConstructor) {
            // The internal field name used by CompactLinkedSet for case‑insensitivity is
            // assumed to be 'caseInsensitive'. Adjust if the actual implementation differs.
            Field flagField = CompactLinkedSet.class.getDeclaredField("caseInsensitive");
            flagField.setAccessible(true);
            flagField.set(defaultSet, Boolean.TRUE);
            assertTrue("After setting internal flag, isCaseInsensitive() should return true",
                    defaultSet.isCaseInsensitive());
        }
    }
}
