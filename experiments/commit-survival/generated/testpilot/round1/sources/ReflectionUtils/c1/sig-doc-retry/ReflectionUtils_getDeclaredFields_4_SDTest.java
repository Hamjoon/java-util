package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_4_SDTest {

    // Superclass with fields that should NOT be returned for the subclass
    static class SuperClass {
        protected int superProtected;
        private static String superStatic;
    }

    // Subclass that declares its own fields
    static class SubClass extends SuperClass {
        private int subPrivate;
        public String subPublic;
        static final double SUB_STATIC_FINAL = 3.14;
    }

    @Test
    public void testGetDeclaredFields() {
        // Act
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);

        // Convert the list of Fields to a Set of field names for easy comparison
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Expected field names declared directly in SubClass (static fields are filtered out by ReflectionUtils)
        Set<String> expected = Set.of(
                "subPrivate",
                "subPublic"
        );

        // Assert that the returned fields exactly match the expected set
        assertThat("Declared fields should include only those defined in SubClass",
                fieldNames, is(equalTo(expected)));

        // Additionally, verify that the list does not contain any inherited fields
        assertFalse("Inherited field 'superProtected' should not be present",
                fieldNames.contains("superProtected"));
        assertFalse("Inherited static field 'superStatic' should not be present",
                fieldNames.contains("superStatic"));
    }
}
