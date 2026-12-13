package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The test accesses the method via a subclass that exposes it, and also via
 * reflection for a map that may be constructed with a case‑insensitive flag.
 */
public class CompactMap_isCaseInsensitive_24_STest {

    /** Subclass that makes the protected method publicly accessible for testing. */
    private static class TestCompactMap extends CompactMap {
        public boolean callIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // 1. Verify the default CompactMap is case‑sensitive (i.e., not case‑insensitive).
        TestCompactMap defaultMap = new TestCompactMap();
        assertFalse("Default CompactMap should not be case‑insensitive",
                defaultMap.callIsCaseInsensitive());

        // 2. If CompactMap provides a constructor that accepts a boolean flag for case‑insensitivity,
        //    verify that constructing it with {@code true} yields a case‑insensitive map.
        try {
            CompactMap ciMap = CompactMap.class
                    .getDeclaredConstructor(boolean.class)
                    .newInstance(true);

            Method isCaseInsensitiveMethod = CompactMap.class
                    .getDeclaredMethod("isCaseInsensitive");
            isCaseInsensitiveMethod.setAccessible(true);

            boolean isCaseInsensitive = (boolean) isCaseInsensitiveMethod.invoke(ciMap);
            assertTrue("CompactMap constructed with true should be case‑insensitive",
                    isCaseInsensitive);
        } catch (NoSuchMethodException ignored) {
            // The constructor with a boolean flag does not exist; the default behavior test is sufficient.
        }
    }
}
