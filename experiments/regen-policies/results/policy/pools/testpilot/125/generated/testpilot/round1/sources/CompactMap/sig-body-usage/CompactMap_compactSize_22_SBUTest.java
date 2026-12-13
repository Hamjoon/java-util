package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class CompactMap_compactSize_22_SBUTest {

    @Test
    public void testCompactSize() throws Exception {
        // --------------------------------------------------------------------
        // 1) Verify that a CompactMap built with a custom compactSize returns
        //    that exact value via the protected compactSize() method.
        // --------------------------------------------------------------------
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                .compactSize(70)
                .build();

        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int customSize = (int) compactSizeMethod.invoke(customMap);
        assertEquals("compactSize() should return the value supplied to the builder", 70, customSize);

        // --------------------------------------------------------------------
        // 2) Verify that a CompactMap built without specifying compactSize
        //    returns the library's default value.
        // --------------------------------------------------------------------
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder()
                .build();

        int defaultSize = (int) compactSizeMethod.invoke(defaultMap);

        // The default is stored in the private static field DEFAULT_COMPACT_SIZE.
        Field defaultField = CompactMap.class.getDeclaredField("DEFAULT_COMPACT_SIZE");
        defaultField.setAccessible(true);
        int expectedDefault = (int) defaultField.get(null);

        assertEquals("compactSize() should return the library default when not configured",
                expectedDefault, defaultSize);
    }
}
