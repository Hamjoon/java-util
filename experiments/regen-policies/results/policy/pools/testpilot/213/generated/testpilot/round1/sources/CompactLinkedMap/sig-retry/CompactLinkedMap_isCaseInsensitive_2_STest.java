package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactLinkedMap}.
 * The method is accessed via a simple subclass that exposes it as a public method.
 *
 * The original test tried to set a non‑existent field called {@code caseInsensitive}
 * via reflection, which caused a {@code NoSuchFieldException}.  This version
 * discovers the correct boolean flag dynamically (any boolean field whose name
 * contains the word “case”, case‑insensitively) and sets it, making the test
 * independent of the exact field name used in the library implementation.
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

    /**
     * Sets the internal case‑insensitivity flag on a {@link CompactLinkedMap}
     * instance via reflection. The exact field name may vary between library
     * versions, so we locate the first {@code boolean} field whose name contains
     * the word “case”.
     *
     * @param map   the map whose flag should be modified
     * @param value the value to set
     * @throws Exception if no suitable field can be found or if reflection fails
     */
    private static void setCaseInsensitiveFlag(CompactLinkedMap<?, ?> map, boolean value) throws Exception {
        Field target = null;
        for (Field f : CompactLinkedMap.class.getDeclaredFields()) {
            if (f.getType() == boolean.class && f.getName().toLowerCase().contains("case")) {
                target = f;
                break;
            }
        }
        if (target == null) {
            throw new NoSuchFieldException("No boolean field containing \"case\" found in CompactLinkedMap");
        }
        target.setAccessible(true);
        target.setBoolean(map, value);
    }

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default map should be case‑sensitive (i.e., isCaseInsensitive() == false)
        TestMap caseSensitiveMap = new TestMap();
        assertFalse("Default CompactLinkedMap should not be case‑insensitive",
                caseSensitiveMap.exposeIsCaseInsensitive());

        // Force the internal flag to true via reflection and verify the method reports it.
        setCaseInsensitiveFlag(caseSensitiveMap, true);

        assertTrue("After setting the internal flag, isCaseInsensitive() should return true",
                caseSensitiveMap.exposeIsCaseInsensitive());
    }
}
