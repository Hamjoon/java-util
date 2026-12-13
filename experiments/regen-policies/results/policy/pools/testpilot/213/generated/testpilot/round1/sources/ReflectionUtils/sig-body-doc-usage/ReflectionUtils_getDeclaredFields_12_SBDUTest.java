package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_12_SBDUTest {

    // Sample class containing a mix of fields that should be filtered by the default filter
    private static class Sample {
        public int a;                     // instance field – should be included
        private String b;                // instance field – should be included
        protected double c;              // instance field – should be included
        static long staticField;         // static field – should be excluded
        int metaClass;                   // Groovy metaClass field – should be excluded
    }

    @Test
    public void testGetDeclaredFields() {
        // First call – obtain the list of fields that pass the default filter
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);

        // Verify that the list is unmodifiable (the contract of ReflectionUtils)
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Extract the field names for easier assertions
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .toList();

        // The default filter should have excluded the static field and the Groovy metaClass field
        assertThat("Returned field list should contain exactly three instance fields",
                fields, hasSize(3));

        // Verify that the expected instance fields are present
        assertThat(fieldNames, containsInAnyOrder("a", "b", "c"));

        // Verify that the filtered-out fields are indeed absent
        assertThat("Static fields must be filtered out", fieldNames, not(hasItem("staticField")));
        assertThat("Groovy metaClass field must be filtered out", fieldNames, not(hasItem("metaClass")));

        // Call the method a second time to ensure caching does not change the result
        List<Field> fieldsSecondCall = ReflectionUtils.getDeclaredFields(Sample.class);
        assertSame("Subsequent calls should return the same cached list instance", fields, fieldsSecondCall);
    }
}
