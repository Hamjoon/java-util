package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_11_STest {

    // Superclass with a field that should NOT be returned by getDeclaredFields
    static class SuperClass {
        protected long superField;
    }

    // Class under test with a mixture of field modifiers
    static class Sample extends SuperClass {
        public int publicField;
        private String privateField;
        protected static double protectedStaticField; // static fields are not returned by getDeclaredFields
        boolean packageField; // package‑private
    }

    @Test
    public void testGetDeclaredFields() {
        // Act
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);

        // Assert that the result is not null and contains exactly the instance fields declared in Sample
        assertNotNull("Returned field list must not be null", fields);
        assertThat("Sample should declare exactly 3 instance fields", fields, hasSize(3));

        // Extract field names for easier verification
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Verify that all declared instance fields are present, regardless of order
        assertThat("Declared field names mismatch",
                fieldNames,
                containsInAnyOrder("publicField", "privateField", "packageField"));

        // Verify that inherited fields are NOT included
        assertThat("Inherited fields must not be present",
                fieldNames,
                not(hasItem("superField")));

        // Verify that static fields are NOT included
        assertThat("Static fields must not be present",
                fieldNames,
                not(hasItem("protectedStaticField")));
    }
}
