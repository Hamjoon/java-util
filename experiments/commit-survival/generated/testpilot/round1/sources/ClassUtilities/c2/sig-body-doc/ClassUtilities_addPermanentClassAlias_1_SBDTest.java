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
        // Arrange: pick a class and a unique alias
        Class<?> targetClass = ArrayList.class;
        String alias = "TestAlias_" + System.nanoTime();

        // Act: register the alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert: the alias can be resolved back to the original class
        Class<?> resolved = ClassUtilities.forName(alias);
        assertNotNull("Resolved class should not be null", resolved);
        assertSame("Alias should resolve to the original class", targetClass, resolved);

        // Also verify that the normal fully‑qualified name still resolves correctly
        Class<?> normal = ClassUtilities.forName(targetClass.getName());
        assertSame("Normal class name should resolve to the original class", targetClass, normal);
    }
}
