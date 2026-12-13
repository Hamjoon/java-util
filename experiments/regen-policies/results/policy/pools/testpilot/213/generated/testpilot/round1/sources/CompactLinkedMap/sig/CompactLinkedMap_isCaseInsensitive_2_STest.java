package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactLinkedMap}.
 * The method is accessed via a simple subclass that exposes it as a public method.
 */
public class CompactLinkedMap_isCaseInsensitive_2_STest {

    /** Simple subclass that makes the protected method publicly accessible. */
    private static class TestMap extends CompactLinkedMap<Object, Object> {
        TestMap() {
            super();
        }

        /** Exposes the protected {@code isCaseInsensitive()} for testing. */
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default map should be case‑sensitive (i.e., isCaseInsensitive() == false)
        TestMap caseSensitiveMap = new TestMap();
        assertFalse("Default CompactLinkedMap should not be case‑insensitive",
                caseSensitiveMap.exposeIsCaseInsensitive());

        // Force the internal flag to true via reflection and verify the method reports it.
        Field flag = CompactLinkedMap.class.getDeclaredField("caseInsensitive");
        flag.setAccessible(true);
        flag.setBoolean(caseSensitiveMap, true);

        assertTrue("After setting the internal flag, isCaseInsensitive() should return true",
                caseSensitiveMap.exposeIsCaseInsensitive());
    }
}
