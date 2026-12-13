package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashMap}
 * (and, for completeness, of its superclass {@link CompactHashMap}).
 *
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashMap_isCaseInsensitive_2_STest {

    /**
     * Verifies that a {@link CompactCIHashMap} created with the default constructor
     * reports that it is case‑insensitive, and that a {@link CompactHashMap}
     * created with the protected {@code boolean} constructor reports the opposite
     * when the flag is {@code false}.
     */
    @Test
    public void testIsCaseInsensitive() throws Exception {
        // --------------------------------------------------------------------
        // 1. Default construction – the map should be case‑insensitive.
        // --------------------------------------------------------------------
        CompactCIHashMap<?, ?> defaultMap = new CompactCIHashMap<>();
        Method isCaseInsensitive = CompactCIHashMap.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitive.setAccessible(true);
        boolean defaultResult = (Boolean) isCaseInsensitive.invoke(defaultMap);
        assertTrue("Default CompactCIHashMap should be case‑insensitive", defaultResult);

        // --------------------------------------------------------------------
        // 2. Construct a map with case‑insensitivity turned off.
        //    The constructor that accepts a boolean flag exists in the
        //    superclass {@link CompactHashMap}, not in CompactCIHashMap.
        // --------------------------------------------------------------------
        Constructor<CompactHashMap> ctor = CompactHashMap.class
                .getDeclaredConstructor(boolean.class);
        ctor.setAccessible(true);
        CompactHashMap<?, ?> caseSensitiveMap = ctor.newInstance(false);

        // The same protected method is inherited, so we can reuse the Method object.
        boolean csResult = (Boolean) isCaseInsensitive.invoke(caseSensitiveMap);
        assertFalse("CompactHashMap created with 'false' should NOT be case‑insensitive",
                csResult);
    }
}
