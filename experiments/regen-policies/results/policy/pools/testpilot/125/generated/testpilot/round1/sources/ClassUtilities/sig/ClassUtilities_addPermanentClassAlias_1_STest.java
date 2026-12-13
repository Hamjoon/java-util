package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassUtilities_addPermanentClassAlias_1_STest {

    @Test
    public void testAddPermanentClassAlias() {
        // Use a well‑known class and a unique alias for the test
        final Class<?> targetClass = java.util.ArrayList.class;
        final String alias = "TestArrayListAlias_12345";

        // Ensure the alias is not already registered (clean state)
        ClassUtilities.clearClassAliases(); // reset any previous state
        assertNull("Alias should not be known before registration",
                ClassUtilities.getClassFromAlias(alias));

        // Register the permanent alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Verify that the alias resolves back to the original class
        Class<?> resolved = ClassUtilities.getClassFromAlias(alias);
        assertNotNull("Alias should resolve to a class after registration", resolved);
        assertSame("Resolved class must be the original class", targetClass, resolved);

        // Verify that the class reports the correct alias
        String reportedAlias = ClassUtilities.getClassAlias(targetClass);
        assertThat("Class should report the newly added alias",
                reportedAlias, equalTo(alias));

        // Clean up to avoid side‑effects on other tests
        ClassUtilities.clearClassAliases();
    }
}
