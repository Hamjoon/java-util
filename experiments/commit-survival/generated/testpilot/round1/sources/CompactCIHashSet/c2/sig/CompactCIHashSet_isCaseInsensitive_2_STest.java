package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashSet}.
 * The test uses a concrete subclass to expose the protected method.
 */
public class CompactCIHashSet_isCaseInsensitive_2_STest {

    /** Simple subclass that exposes the protected {@code isCaseInsensitive()} method. */
    private static class ExposedCIHashSet<E> extends CompactCIHashSet<E> {
        /** Returns the value of the protected {@code isCaseInsensitive()} method. */
        boolean exposeIsCaseInsensitive() {
            return isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Create an instance of the subclass.
        ExposedCIHashSet<String> set = new ExposedCIHashSet<>();

        // By contract CompactCIHashSet is case‑insensitive, so the method should return true.
        assertTrue("CompactCIHashSet should report being case‑insensitive", set.exposeIsCaseInsensitive());

        // Adding elements must not change the case‑insensitivity flag.
        set.add("Hello");
        set.add("world");
        assertTrue("Case‑insensitivity flag must remain true after adding elements",
                set.exposeIsCaseInsensitive());

        // Removing elements also must not affect the flag.
        set.remove("Hello");
        assertTrue("Case‑insensitivity flag must remain true after removing elements",
                set.exposeIsCaseInsensitive());
    }
}
