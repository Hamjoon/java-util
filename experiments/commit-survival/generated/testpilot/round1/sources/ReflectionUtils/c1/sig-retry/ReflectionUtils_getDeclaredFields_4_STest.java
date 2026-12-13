package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_4_STest {

    // Simple class hierarchy to exercise the utility method
    static class Base {
        private int baseField;
        protected String protectedField;
    }

    static class Sub extends Base {
        public double subField;
        static int staticField;          // should be ignored by ReflectionUtils#getDeclaredFields
    }

    @Test
    public void testGetDeclaredFields() {
        // Act
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sub.class);

        // Verify that only the instance (non‑static) fields declared **in Sub** are returned.
        // ReflectionUtils#getDeclaredFields does **not** walk the class hierarchy, so we expect
        // exactly one field: "subField".
        assertThat("Exactly one instance field should be returned", fields, hasSize(1));

        // Extract the field names for easier assertion
        List<String> fieldNames = fields.stream()
                                         .map(Field::getName)
                                         .collect(Collectors.toList());

        // The expected field name (order is not important – there is only one)
        assertThat(fieldNames, containsInAnyOrder("subField"));
    }
}
