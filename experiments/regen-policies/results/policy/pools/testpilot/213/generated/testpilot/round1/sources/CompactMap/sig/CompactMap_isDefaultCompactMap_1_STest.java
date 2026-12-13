package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CompactMap#isDefaultCompactMap()}.
 */
public class CompactMap_isDefaultCompactMap_1_STest {

    @Test
    public void testIsDefaultCompactMap() {
        // Obtain the default (singleton) CompactMap instance via reflection.
        CompactMap defaultMap;
        try {
            Field defaultField = CompactMap.class.getDeclaredField("DEFAULT");
            defaultField.setAccessible(true);
            defaultMap = (CompactMap) defaultField.get(null);
        } catch (Exception e) {
            fail("Unable to access CompactMap.DEFAULT field: " + e);
            return; // unreachable, fail already called
        }

        // The default instance must report true.
        assertTrue("The default CompactMap instance should report true for isDefaultCompactMap()", 
                   defaultMap.isDefaultCompactMap());

        // A freshly constructed CompactMap should not be the default instance.
        CompactMap mutableMap = new CompactMap();
        assertFalse("A new CompactMap instance should report false for isDefaultCompactMap()", 
                    mutableMap.isDefaultCompactMap());

        // Adding entries must not turn a mutable map into the default.
        mutableMap.put("key", "value");
        assertFalse("A CompactMap with entries should still report false for isDefaultCompactMap()", 
                    mutableMap.isDefaultCompactMap());
    }
}
