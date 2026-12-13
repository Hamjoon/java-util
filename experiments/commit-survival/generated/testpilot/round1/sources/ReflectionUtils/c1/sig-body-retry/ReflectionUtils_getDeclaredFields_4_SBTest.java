package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_4_SBTest {

    // Simple hierarchy to verify that only fields declared directly on the class are returned.
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static final double SUPER_CONSTANT = 3.14;
    }

    static class SubClass extends SuperClass {
        private int subPrivate;
        public String subPublic;
        static long subStatic;
    }

    @Test
    public void testGetDeclaredFields() {
        // First call – builds and caches the field list.
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(SubClass.class);
        // Second call – should retrieve the same cached list instance.
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(SubClass.class);

        // Verify caching (same object reference).
        assertSame("The cached list should be returned on subsequent calls", firstCall, secondCall);

        // Verify that only fields declared in SubClass are present.
        // ReflectionUtils deliberately excludes static fields, so we expect only the two instance fields.
        assertEquals("SubClass should have exactly two declared instance fields", 2, firstCall.size());

        // Collect field names for easier matching.
        assertThat(
                "Declared fields should be exactly the instance fields defined in SubClass",
                firstCall,
                containsInAnyOrder(
                        hasProperty("name", equalTo("subPrivate")),
                        hasProperty("name", equalTo("subPublic"))
                )
        );

        // Ensure that inherited fields are NOT included.
        boolean containsSuperField = firstCall.stream()
                .anyMatch(f -> f.getName().equals("superPrivate") ||
                               f.getName().equals("superProtected") ||
                               f.getName().equals("SUPER_CONSTANT"));
        assertFalse("Inherited fields must not be present in the result", containsSuperField);
    }
}
