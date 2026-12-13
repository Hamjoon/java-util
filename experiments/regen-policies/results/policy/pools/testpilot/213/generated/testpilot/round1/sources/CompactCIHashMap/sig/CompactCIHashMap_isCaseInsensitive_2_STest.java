package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for the protected {@code isCaseInsensitive()} method of {@link CompactCIHashMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashMap_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Arrange: create an instance of the map (default constructor)
        CompactCIHashMap map = new CompactCIHashMap();

        // Act: obtain and invoke the protected method via reflection
        Method isCaseInsensitiveMethod = CompactCIHashMap.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);
        boolean caseInsensitive = (Boolean) isCaseInsensitiveMethod.invoke(map);

        // Assert: the map should report that it is case‑insensitive
        assertTrue("CompactCIHashMap should report being case‑insensitive", caseInsensitive);
    }
}
