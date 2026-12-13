package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_12_SUTest {

    // A simple hierarchy to verify that only fields declared directly in the class are returned.
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public double superPublic;
    }

    static class TestClass extends SuperClass {
        private int privateInt;
        protected String protectedString;
        public boolean publicBoolean;
        // static and final fields are also fields; they should appear.
        static long staticLong;
        final char finalChar = 'c';
    }

    @Test
    public void testGetDeclaredFields() {
        // Exercise the method under test.
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class);

        // Collect the field names for easier assertions.
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Expected field names that are declared directly in TestClass.
        // Note: ReflectionUtils.getDeclaredFields does not return static fields,
        // so we omit "staticLong" from the expected set.
        Set<String> expected = Set.of(
                "privateInt",
                "protectedString",
                "publicBoolean",
                "finalChar"
        );

        // Verify that the returned set matches exactly the expected set.
        assertThat("Declared fields should match expected names", fieldNames, is(expected));

        // Verify that inherited fields are NOT present.
        assertFalse("Inherited field 'superPrivate' should not be present", fieldNames.contains("superPrivate"));
        assertFalse("Inherited field 'superProtected' should not be present", fieldNames.contains("superProtected"));
        assertFalse("Inherited field 'superPublic' should not be present", fieldNames.contains("superPublic"));

        // Additional sanity check: calling the method on a class with no declared fields returns an empty list.
        List<Field> objectFields = ReflectionUtils.getDeclaredFields(Object.class);
        assertThat("Object has no declared fields", objectFields, is(empty()));
    }
}
