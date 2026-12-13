package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

public class ClassUtilities_removePermanentClassAlias_3_SBTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Access the private static map that holds permanent aliases
        Field field = ClassUtilities.class.getDeclaredField("nameToClass");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> nameToClass = (Map<String, Class<?>>) field.get(null);

        // Ensure a clean state for the test key
        String testAlias = "testAlias";
        nameToClass.remove(testAlias);

        // Insert a known alias -> class mapping
        nameToClass.put(testAlias, Integer.class);
        assertTrue("Alias should be present before removal", nameToClass.containsKey(testAlias));

        // Invoke the method under test
        ClassUtilities.removePermanentClassAlias(testAlias);

        // Verify that the alias has been removed
        assertFalse("Alias should be removed after calling removePermanentClassAlias", nameToClass.containsKey(testAlias));
    }
}
