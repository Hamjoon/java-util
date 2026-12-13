package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_12_STest {

    // Base class with several fields of different visibility
    static class BaseClass {
        private int basePrivate;
        protected String baseProtected;
        public double basePublic;
    }

    // Subclass that adds its own fields
    static class SubClass extends BaseClass {
        private boolean subPrivate;
        public long subPublic;
    }

    @Test
    public void testGetDeclaredFields() {
        // Act: retrieve all declared fields for SubClass using the utility method
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);

        // Assert: the result is not null and contains the expected number of fields
        assertNotNull("Returned field list should not be null", fields);
        // SubClass declares 2 fields, BaseClass declares 3 fields → total 5
        assertThat("Unexpected number of fields returned", fields, hasSize(5));

        // Collect the field names for easier verification
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Verify that all fields from both SubClass and BaseClass are present
        assertThat(fieldNames, containsInAnyOrder(
                "subPrivate", "subPublic",
                "basePrivate", "baseProtected", "basePublic"
        ));
    }
}
