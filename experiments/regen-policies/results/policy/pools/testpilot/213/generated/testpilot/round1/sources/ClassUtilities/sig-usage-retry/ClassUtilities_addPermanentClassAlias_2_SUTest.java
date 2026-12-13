package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myArrayListAlias";
        final Class<?> expected = java.util.ArrayList.class;

        // Ensure a clean state – the alias might have been left over from another test.
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception ignored) {
            // No‑op – removal of a non‑existent alias is harmless.
        }

        // The alias should not be resolvable before it is added.
        try {
            ClassUtilities.forName(alias, null);
            fail("Alias '" + alias + "' should not be known before adding it.");
        } catch (Exception ignored) {
            // Expected – alias not yet registered.
        }

        // Register the alias permanently.
        ClassUtilities.addPermanentClassAlias(expected, alias);

        // Verify that the alias now resolves to the expected class.
        Class<?> actual = ClassUtilities.forName(alias, null);
        assertEquals("Alias should resolve to the class it was bound to.", expected, actual);

        // Clean‑up: remove the alias so it does not affect other tests.
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal the alias must no longer be resolvable.
        try {
            ClassUtilities.forName(alias, null);
            fail("Alias '" + alias + "' should have been removed.");
        } catch (Exception ignored) {
            // Expected – alias has been removed.
        }
    }
}
