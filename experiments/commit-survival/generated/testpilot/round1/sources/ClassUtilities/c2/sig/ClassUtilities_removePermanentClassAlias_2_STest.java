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
        // Arrange: add a known permanent alias
        String alias = "MyArrayListAlias";
        Class<?> expectedClass = ArrayList.class;
        ClassUtilities.addPermanentClassAlias(alias, expectedClass);

        // Verify that the alias resolves correctly before removal
        Class<?> beforeRemoval = ClassUtilities.getClassFromAlias(alias);
        assertEquals("Alias should resolve to the expected class before removal", expectedClass, beforeRemoval);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: after removal the alias should no longer resolve (null)
        Class<?> afterRemoval = ClassUtilities.getClassFromAlias(alias);
        assertNull("Alias should no longer resolve after removal", afterRemoval);
    }
}
