package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link ClassUtilities#getAllSupertypes(Class)}.
 */
public class ClassUtilities_getAllSupertypes_23_SBDTest {

    // ----- Test hierarchy -------------------------------------------------
    interface I1 {}
    interface I2 extends I1 {}
    interface I3 extends I2 {}

    static class Base implements I3 {}
    static class Derived extends Base implements I2 {}

    // ----------------------------------------------------------------------
    @Test
    public void testGetAllSupertypes() {
        // 1. Complex class hierarchy
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(Derived.class);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(
                Derived.class,
                Base.class,
                Object.class,
                I1.class,
                I2.class,
                I3.class
        ));
        assertEquals("Derived hierarchy should contain all superclasses and interfaces", expected, result);

        // 2. Interface hierarchy (no concrete class)
        Set<Class<?>> ifaceResult = ClassUtilities.getAllSupertypes(I3.class);
        Set<Class<?>> ifaceExpected = new HashSet<>(Arrays.asList(
                I3.class,
                I2.class,
                I1.class
        ));
        assertEquals("Interface hierarchy should contain the interface and its super‑interfaces", ifaceExpected, ifaceResult);

        // 3. java.lang.Object – the root of the class hierarchy
        Set<Class<?>> objectResult = ClassUtilities.getAllSupertypes(Object.class);
        assertEquals("Object should only contain itself", Collections.singleton(Object.class), objectResult);

        // 4. Primitive type – has no super‑type other than itself
        Set<Class<?>> primitiveResult = ClassUtilities.getAllSupertypes(int.class);
        assertEquals("Primitive type should only contain itself", Collections.singleton(int.class), primitiveResult);
    }
}
