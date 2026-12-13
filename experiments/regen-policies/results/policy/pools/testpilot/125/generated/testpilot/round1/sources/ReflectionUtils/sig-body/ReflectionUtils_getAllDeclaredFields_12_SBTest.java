package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_12_SBTest {

    // Simple class hierarchy to exercise inheritance handling.
    static class BaseClass {
        private int aBase;
        protected String bBase;
        public double cBase;
    }

    static class DerivedClass extends BaseClass {
        private long aDerived;
        public boolean dDerived;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Predicate that selects fields whose name starts with "a"
        Predicate<Field> aFields = f -> f.getName().startsWith("a");

        // Invoke the method under test
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(DerivedClass.class, aFields);

        // Verify that we got exactly the two fields whose names start with "a"
        assertEquals("Expected exactly two fields matching the predicate", 2, fields.size());
        assertThat("Fields should be aBase and aDerived (order not important)",
                fields,
                Matchers.containsInAnyOrder(
                        Matchers.hasProperty("name", Matchers.is("aBase")),
                        Matchers.hasProperty("name", Matchers.is("aDerived"))
                ));

        // Verify that the returned list is unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that a null class argument results in a NullPointerException (or IllegalArgumentException)
        try {
            ReflectionUtils.getAllDeclaredFields(null, f -> true);
            fail("Expected exception for null class argument");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected
        }

        // Verify that a null predicate argument results in a NullPointerException (or IllegalArgumentException)
        try {
            ReflectionUtils.getAllDeclaredFields(DerivedClass.class, null);
            fail("Expected exception for null predicate argument");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected
        }
    }
}
