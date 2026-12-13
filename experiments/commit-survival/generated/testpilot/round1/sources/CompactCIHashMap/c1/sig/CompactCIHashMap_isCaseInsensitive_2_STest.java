package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashMap_isCaseInsensitive_2_STest {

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
        //    The constructor that accepts a boolean flag is protected, so we
        //    obtain it via reflection and force accessibility.
        // --------------------------------------------------------------------
        Constructor<CompactCIHashMap> ctor = CompactCIHashMap.class
                .getDeclaredConstructor(boolean.class);
        ctor.setAccessible(true);
        CompactCIHashMap<?, ?> caseSensitiveMap = ctor.newInstance(false);

        boolean csResult = (Boolean) isCaseInsensitive.invoke(caseSensitiveMap);
        assertFalse("CompactCIHashMap created with 'false' should NOT be case‑insensitive",
                csResult);
    }
}
