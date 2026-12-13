package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_getAllSupertypes_23_SDTest {

    // Simple interface hierarchy
    interface IA {}
    interface IB extends IA {}
    interface IC {}

    // Superclass that implements one interface
    static class Super implements IB {}

    // Subclass that extends Super and implements another interface
    static class Sub extends Super implements IC {}

    @Test
    public void testGetAllSupertypes() {
        // Act
        Set<Class<?>> supertypes = ClassUtilities.getAllSupertypes(Sub.class);

        // Expected classes
        Class<?>[] expected = new Class<?>[] {
                Sub.class,               // the class itself
                Super.class,             // direct superclass
                Object.class,            // top of the hierarchy
                IB.class,                // interface implemented by Super
                IA.class,                // super‑interface of IB
                IC.class                 // interface implemented directly by Sub
        };

        // Verify that all expected types are present
        for (Class<?> exp : expected) {
            assertTrue("Expected type missing: " + exp.getName(), supertypes.contains(exp));
        }

        // Verify that no extra types are present (size should match expected count)
        assertEquals("Unexpected number of supertypes returned", expected.length, supertypes.size());

        // Verify that an unrelated type is not present
        assertFalse("Unrelated type should not be present", supertypes.contains(String.class));
    }
}
