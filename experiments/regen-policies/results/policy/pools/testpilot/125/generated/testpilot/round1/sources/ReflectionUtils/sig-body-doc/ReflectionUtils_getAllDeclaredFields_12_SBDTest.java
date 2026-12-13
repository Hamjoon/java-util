package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

public class ReflectionUtils_getAllDeclaredFields_12_SBDTest {

    // Superclass with a mix of static and instance fields
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        protected static double superStatic;
    }

    // Subclass that adds its own fields
    static class SubClass extends SuperClass {
        private long subPrivate;
        public boolean subPublic;
        static final int subStaticFinal = 42;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Predicate that excludes static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // Invoke the method under test
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);

        // Expected field names in order: subclass fields first, then superclass fields
        String[] expectedOrder = {"subPrivate", "subPublic", "superPublic", "superPrivate"};
        assertEquals("Unexpected number of fields returned", expectedOrder.length, fields.size());

        // Verify order and names
        for (int i = 0; i < expectedOrder.length; i++) {
            assertEquals("Field order mismatch at index " + i,
                    expectedOrder[i], fields.get(i).getName());
        }

        // Verify the list is unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify IllegalArgumentException for null predicate argument
        try {
            ReflectionUtils.getAllDeclaredFields(SubClass.class, null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
