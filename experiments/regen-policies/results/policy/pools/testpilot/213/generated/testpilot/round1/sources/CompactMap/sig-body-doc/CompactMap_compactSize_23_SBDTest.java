package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CompactMap_compactSize_23_SBDTest {

    @Test
    public void testCompactSize() throws Exception {
        // Create a concrete subclass that exposes the protected compactSize() method
        class ExposedCompactMap extends CompactMap<Object, Object> {
            public int getCompactSize() {
                return super.compactSize();
            }
        }

        ExposedCompactMap map = new ExposedCompactMap();

        // Invoke the exposed method
        int actualCompactSize = map.getCompactSize();

        // Retrieve the expected default value via reflection (DEFAULT_COMPACT_SIZE is a private static final field)
        Field defaultField = CompactMap.class.getDeclaredField("DEFAULT_COMPACT_SIZE");
        defaultField.setAccessible(true);
        int expectedCompactSize = (int) defaultField.get(null);

        // Verify that the compactSize() method returns the default value
        assertEquals("compactSize() should return the default compact size", expectedCompactSize, actualCompactSize);
    }
}
