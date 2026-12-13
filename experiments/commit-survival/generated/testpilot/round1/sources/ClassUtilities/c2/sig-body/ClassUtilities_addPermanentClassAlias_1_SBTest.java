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

    /** Simple class used only for alias testing. */
    public static class Dummy {}

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Arrange: ensure the alias is not already present
        String alias = "DummyAlias";
        // (We cannot guarantee the internal map is empty, but we can remove the alias if it exists)
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> nameToClass = (Map<String, Class<?>>) mapField.get(null);
        nameToClass.remove(alias);

        // Act: add the permanent alias
        ClassUtilities.addPermanentClassAlias(Dummy.class, alias);

        // Assert: the internal map now contains the alias pointing to Dummy.class
        assertTrue("Alias should be present after addPermanentClassAlias", nameToClass.containsKey(alias));
        assertEquals("Alias should map to the correct class", Dummy.class, nameToClass.get(alias));
    }
}
