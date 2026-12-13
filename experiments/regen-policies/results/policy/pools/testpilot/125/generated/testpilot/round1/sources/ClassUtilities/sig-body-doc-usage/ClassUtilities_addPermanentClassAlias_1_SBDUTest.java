package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#addPermanentClassAlias(Class, String)}.
 */
public class ClassUtilities_addPermanentClassAlias_1_SBDUTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Arrange
        String alias = "TestArrayListAlias";
        Class<?> targetClass = ArrayList.class;

        // Ensure the alias is not already present (clean state)
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> nameToClass = (Map<String, Class<?>>) mapField.get(null);
        nameToClass.remove(alias); // just in case a previous test left it behind

        // Act
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert that the alias was added correctly
        assertTrue("Alias should be present after addPermanentClassAlias", nameToClass.containsKey(alias));
        assertEquals("Alias should map to the correct class", targetClass, nameToClass.get(alias));

        // Clean‑up: remove the alias and verify removal
        ClassUtilities.removePermanentClassAlias(alias);
        assertFalse("Alias should be removed after removePermanentClassAlias", nameToClass.containsKey(alias));
    }
}
