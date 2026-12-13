package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Arrange
        Class<?> targetClass = java.util.ArrayList.class;
        String alias = "MyArrayListAlias";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Pre‑condition: the alias should not be resolvable yet.
        try {
            ClassUtilities.forName(alias, loader);
            fail("Expected ClassNotFoundException before alias registration");
        } catch (ClassNotFoundException ignored) {
            // expected
        }

        // Act: register the permanent alias.
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert: the alias now resolves to the original class.
        Class<?> resolved = ClassUtilities.forName(alias, loader);
        assertSame("Alias should resolve to the original class", targetClass, resolved);
    }
}
