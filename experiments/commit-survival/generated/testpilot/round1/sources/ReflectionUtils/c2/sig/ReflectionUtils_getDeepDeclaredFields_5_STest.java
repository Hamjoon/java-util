package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getDeepDeclaredFields_5_STest {

    // Simple inheritance hierarchy for testing
    public static class SuperClass {
        private int superField;
    }

    public static class SubClass extends SuperClass {
        protected String subField;
    }

    @Test
    public void testGetDeepDeclaredFields() {
        // Act
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubClass.class);

        // Assert collection is not null and contains exactly the two declared fields
        assertNotNull("Returned collection should not be null", fields);
        assertEquals("Should contain fields from both subclass and superclass", 2, fields.size());

        // Extract field names for easier verification
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Verify that both expected field names are present, order does not matter
        assertThat(fieldNames, Matchers.containsInAnyOrder("superField", "subField"));
    }
}
