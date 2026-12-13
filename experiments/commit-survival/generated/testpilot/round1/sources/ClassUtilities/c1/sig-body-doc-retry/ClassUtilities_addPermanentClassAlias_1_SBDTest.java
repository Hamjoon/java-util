package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#addPermanentClassAlias(Class, String)}.
 */
public class ClassUtilities_addPermanentClassAlias_1_SBDTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Arrange: pick a class and an alias that is unlikely to clash with existing aliases
        Class<?> targetClass = ArrayList.class;
        String alias = "MyArrayListAliasForTesting";

        // Act: register the alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert: the alias resolves to the original class via ClassUtilities.forName
        ClassLoader cl = ClassUtilities.class.getClassLoader(); // use the same loader used by ClassUtilities
        Class<?> resolved = ClassUtilities.forName(alias, cl);
        assertNotNull("Resolved class should not be null", resolved);
        assertEquals("Alias should resolve to the target class", targetClass, resolved);

        // Also verify that the original fully‑qualified name still resolves correctly
        Class<?> original = ClassUtilities.forName(targetClass.getName(), cl);
        assertEquals("Original class name should still resolve correctly", targetClass, original);
    }
}
