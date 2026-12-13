package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactMap_compactSize_22_SBTest {

    /**
     * Verifies that {@code compactSize()} returns the value of the
     * {@code DEFAULT_COMPACT_SIZE} constant defined in {@link CompactMap}.
     */
    @Test
    public void testCompactSize() throws Exception {
        // Obtain the expected default size via reflection (the field is package‑private or private).
        Field defaultSizeField = CompactMap.class.getDeclaredField("DEFAULT_COMPACT_SIZE");
        defaultSizeField.setAccessible(true);
        int expectedDefaultSize = (int) defaultSizeField.get(null);

        // Create a concrete subclass that makes the protected method accessible.
        class TestMap extends CompactMap<Object, Object> {
            public int getCompactSize() {
                return super.compactSize();
            }
        }

        TestMap map = new TestMap();
        int actualSize = map.getCompactSize();

        assertEquals("compactSize() should return the DEFAULT_COMPACT_SIZE constant",
                     expectedDefaultSize, actualSize);
    }
}
