package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_12_SDTest {

    // Superclass with a mix of static and instance fields
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        protected static long superStatic;
    }

    // Subclass that adds its own fields
    static class SubClass extends SuperClass {
        private double subPrivate;
        public boolean subPublic;
        public static final String SUB_CONSTANT = "CONST";
    }

    @Test
    public void testGetAllDeclaredFields() throws Exception {
        // Filter that excludes static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // Retrieve fields from SubClass hierarchy
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);

        // Expected order: subclass fields first (declaration order), then superclass fields (declaration order)
        assertThat(fields, Matchers.contains(
                SubClass.class.getDeclaredField("subPrivate"),
                SubClass.class.getDeclaredField("subPublic"),
                SuperClass.class.getDeclaredField("superPublic"),
                SuperClass.class.getDeclaredField("superPrivate")
        ));

        // Verify the returned list is unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) {
        }

        // Verify IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
        }

        // Verify IllegalArgumentException for null predicate argument
        try {
            ReflectionUtils.getAllDeclaredFields(SubClass.class, null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
