package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, Collection)}.
 */
public class ReflectionUtils_getDeclaredFields_6_STest {

    // Simple class hierarchy to exercise the utility method.
    static class BaseClass {
        private int baseField;
    }

    static class SubClass extends BaseClass {
        public String subField;
        protected double anotherField;
    }

    @Test
    public void testGetDeclaredFields() {
        // Arrange
        Collection<Field> fields = new ArrayList<>();

        // Act
        ReflectionUtils.getDeclaredFields(SubClass.class, fields);

        // Assert
        // The utility method collects only the fields that are visible to reflection
        // (i.e., it does not include private fields declared in super‑classes).
        // Therefore we expect only the two fields declared directly in SubClass.
        assertEquals("Unexpected number of fields collected", 2, fields.size());

        List<String> fieldNames = new ArrayList<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }

        // Verify that the expected field names are present, order is not important.
        assertThat(fieldNames, Matchers.containsInAnyOrder("subField", "anotherField"));
    }
}
