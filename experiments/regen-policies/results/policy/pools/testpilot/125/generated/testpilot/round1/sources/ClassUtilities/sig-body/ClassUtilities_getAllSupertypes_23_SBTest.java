package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link ClassUtilities#getAllSupertypes(Class)}.
 */
public class ClassUtilities_getAllSupertypes_23_SBTest {

    // ----- Test hierarchy -------------------------------------------------
    // Interface hierarchy
    interface IRoot {}
    interface IChild extends IRoot {}

    // Another unrelated interface
    interface IExtra {}

    // Base class implements IExtra
    static class Base implements IExtra {}

    // Derived class extends Base and implements IChild
    static class Derived extends Base implements IChild {}

    // ---------------------------------------------------------------------

    @Test
    public void testGetAllSupertypes() {
        // Build the expected set of supertypes for Derived.class
        Set<Class<?>> expected = new HashSet<>();
        expected.add(Derived.class);   // the class itself
        expected.add(Base.class);      // direct superclass
        expected.add(Object.class);    // ultimate superclass
        expected.add(IChild.class);    // directly implemented interface
        expected.add(IRoot.class);     // super‑interface of IChild
        expected.add(IExtra.class);    // interface implemented by Base

        // Invoke the method under test
        Set<Class<?>> actual = ClassUtilities.getAllSupertypes(Derived.class);

        // Verify that the returned set matches the expected set exactly
        assertEquals("The set of supertypes does not match the expected hierarchy", expected, actual);
    }
}
