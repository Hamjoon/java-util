package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The test accesses the method via a package‑private subclass that exposes it
 * and manipulates the internal {@code copyIterator} flag via reflection.
 */
public class CompactLinkedMap_useCopyIterator_2_STest {

    /** Simple subclass that makes the protected method publicly accessible. */
    static class TestCompactLinkedMap extends CompactLinkedMap<Object, Object> {
        /** Exposes the protected {@code useCopyIterator()} for testing. */
        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        TestCompactLinkedMap map = new TestCompactLinkedMap();

        // By default the flag should be false (no copy iterator).
        assertFalse("Default useCopyIterator() should be false", map.callUseCopyIterator());

        // Obtain the private field that stores the flag.
        Field copyIterField = CompactLinkedMap.class.getDeclaredField("copyIterator");
        copyIterField.setAccessible(true);

        // Set the flag to true and verify the method reflects the change.
        copyIterField.set(map, Boolean.TRUE);
        assertTrue("useCopyIterator() should return true after flag is set to true",
                map.callUseCopyIterator());

        // Set the flag back to false and verify again.
        copyIterField.set(map, Boolean.FALSE);
        assertFalse("useCopyIterator() should return false after flag is set to false",
                map.callUseCopyIterator());
    }
}
