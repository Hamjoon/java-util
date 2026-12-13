package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#removePermanentClassAlias(String)}.
 */
public class ClassUtilities_removePermanentClassAlias_2_STest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange
        final String alias = "MyArrayListAlias";
        // Ensure a clean state in case the alias is already present from another test run
        ClassUtilities.removePermanentClassAlias(alias);
        // Verify it is indeed absent
        assertNull("Alias should not exist before adding it", ClassUtilities.getClassForAlias(alias));

        // Act – add a permanent alias and verify it works
        ClassUtilities.addPermanentClassAlias(alias, ArrayList.class);
        assertEquals("Alias should resolve to ArrayList after adding",
                ArrayList.class, ClassUtilities.getClassForAlias(alias));

        // Act – now remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert – the alias should no longer resolve to a class
        assertNull("Alias should be removed and resolve to null", ClassUtilities.getClassForAlias(alias));

        // Additionally, the class should no longer map back to the removed alias
        // (ClassUtilities.getClassAlias may return a default alias; we only assert it is not the removed one)
        String classAlias = ClassUtilities.getClassAlias(ArrayList.class);
        assertTrue("Class alias for ArrayList should not be the removed alias",
                classAlias == null || !classAlias.equals(alias));
    }
}
