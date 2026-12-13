package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ClassUtilities#getAllSupertypes(Class)}.
 */
public class ClassUtilities_getAllSupertypes_23_STest {

    // Simple type hierarchy used for the test
    interface A {}
    interface B extends A {}
    static class Super implements B {}
    static class Sub extends Super implements A {}

    @Test
    public void testGetAllSupertypes() {
        // Expected supertypes of Sub: the class itself, its direct superclass,
        // all interfaces (direct and indirect), and Object
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(
                Sub.class,      // the class itself (returned by the utility)
                Object.class,   // root of the hierarchy
                Super.class,    // direct superclass
                A.class,        // directly implemented by Sub and also via B
                B.class         // interface extended by A
        ));

        Set<Class<?>> actual = ClassUtilities.getAllSupertypes(Sub.class);

        // The method should return exactly the expected set (order is irrelevant)
        assertEquals("The set of supertypes returned by ClassUtilities.getAllSupertypes is incorrect.",
                expected, actual);
    }
}
