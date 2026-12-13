package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SBDTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // a unique alias that is not used anywhere else
        final String alias = "com.cedarsoftware.util.TestArrayListAlias";

        // Before registration the alias must not resolve
        try {
            ClassUtilities.getClassForName(alias);
            fail("Alias should not be resolvable before it is registered");
        } catch (ClassNotFoundException ignored) {
            // expected
        }

        // Register the alias permanently
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

        // After registration the alias must resolve to the original class
        Class<?> resolved = ClassUtilities.getClassForName(alias);
        assertSame("Alias should resolve to the original class", ArrayList.class, resolved);
    }
}
