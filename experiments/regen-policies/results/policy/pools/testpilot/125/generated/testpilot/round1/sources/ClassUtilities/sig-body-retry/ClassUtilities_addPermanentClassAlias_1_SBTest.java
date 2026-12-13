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
        // Arrange
        Class<?> targetClass = java.util.ArrayList.class;
        String alias = "MyArrayListAlias";

        // Act
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert – the alias resolves to the original class via the internal map
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> nameToClass = (Map<String, Class<?>>) mapField.get(null);
        assertSame("Alias should resolve to the class that was registered",
                targetClass, nameToClass.get(alias));

        // Clean‑up: remove the alias so it does not affect other tests
        nameToClass.remove(alias);
    }
}
