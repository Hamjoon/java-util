package com.cedarsoftware.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SDTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Arrange – create a unique alias and associate it with a known class
        final String alias = "ArrayListAliasForTest";
        final Class<?> expectedClass = java.util.ArrayList.class;
        final ClassLoader loader = ClassUtilities.class.getClassLoader();

        // Act – add the alias, verify it works, then remove it
        ClassUtilities.addPermanentClassAlias(alias, expectedClass.getName());
        assertEquals("Alias should resolve to the expected class before removal",
                     expectedClass, ClassUtilities.forName(alias, loader));

        ClassUtilities.removePermanentClassAlias(alias);

        // Assert – after removal the alias must no longer be resolvable
        try {
            ClassUtilities.forName(alias, loader);
            fail("Expected ClassNotFoundException after removing the permanent alias");
        } catch (ClassNotFoundException ignored) {
            // Expected outcome
        }
    }
}
