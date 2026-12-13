package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getDeclaredFields_11_SDUTest {

    // ----- Test fixtures ----------------------------------------------------
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
    }

    static class SubClass extends SuperClass {
        public int subPublic;
        private String subPrivate;
        static int subStatic;
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    public void testGetDeclaredFields() {
        // 1. Retrieve *all* declared fields of SubClass (filter that always returns true)
        Predicate<Field> allFilter = f -> true;
        List<Field> allFieldsFirstCall = ReflectionUtils.getDeclaredFields(SubClass.class, allFilter);
        List<Field> allFieldsSecondCall = ReflectionUtils.getDeclaredFields(SubClass.class, allFilter);

        // Verify that only fields declared directly in SubClass are returned (3 fields)
        assertThat(allFieldsFirstCall, hasSize(3));
        assertThat(allFieldsFirstCall, containsInAnyOrder(
                hasProperty("name", is("subPublic")),
                hasProperty("name", is("subPrivate")),
                hasProperty("name", is("subStatic"))
        ));

        // Verify caching – the same (unmodifiable) list instance should be returned for identical calls
        assertSame("Result should be cached and identical on subsequent calls", allFieldsFirstCall, allFieldsSecondCall);

        // 2. Filter out static fields – expect only the two non‑static fields
        Predicate<Field> nonStaticFilter = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getDeclaredFields(SubClass.class, nonStaticFilter);
        assertThat(nonStaticFields, hasSize(2));
        assertThat(nonStaticFields, containsInAnyOrder(
                hasProperty("name", is("subPublic")),
                hasProperty("name", is("subPrivate"))
        ));

        // 3. Verify that a private field is made accessible by the utility
        Field privateField = nonStaticFields.stream()
                .filter(f -> f.getName().equals("subPrivate"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("subPrivate not found"));
        assertTrue("Private field should be accessible", privateField.isAccessible());

        // 4. The returned list must be unmodifiable
        try {
            nonStaticFields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 5. IllegalArgumentException when class argument is null
        try {
            ReflectionUtils.getDeclaredFields(null, allFilter);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 6. IllegalArgumentException when filter argument is null
        try {
            // Cast null to Predicate<Field> to disambiguate the overloaded method call
            ReflectionUtils.getDeclaredFields(SubClass.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null filter argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
