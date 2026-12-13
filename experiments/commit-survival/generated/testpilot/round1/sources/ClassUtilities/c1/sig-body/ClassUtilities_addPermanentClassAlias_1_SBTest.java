package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#addPermanentClassAlias(Class, String)}.
 */
public class ClassUtilities_addPermanentClassAlias_1_SBTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Arrange: obtain the private static map that stores the aliases
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) mapField.get(null);

        // Ensure a clean state for the test
        aliasMap.clear();

        String alias = "MyStringAlias";
        Class<?> targetClass = String.class;

        // Act: add the permanent alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert: the map now contains the alias pointing to the correct class
        assertTrue("Alias map should contain the new alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the expected class", targetClass, aliasMap.get(alias));
    }
}
