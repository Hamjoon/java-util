package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_4_SBDTest {

    // Simple inheritance hierarchy to verify that only fields declared directly on the class are returned.
    static class Base {
        private int baseInt;
        protected String baseString;
    }

    static class Derived extends Base {
        public double derivedDouble;
        private static final long staticLong = 42L;
    }

    @Test
    public void testGetDeclaredFields() {
        // Act: retrieve the declared fields for the Derived class.
        List<Field> fields = ReflectionUtils.getDeclaredFields(Derived.class);

        // Assert: only the fields declared in Derived are present (2 fields total).
        assertThat("Derived should have exactly 2 declared fields", fields, hasSize(2));

        // Extract the field names for easier verification.
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .toList();

        // Verify that the expected field names are present, regardless of order.
        assertThat("Declared field names should match those defined in Derived",
                fieldNames, containsInAnyOrder("derivedDouble", "staticLong"));

        // Additionally, ensure that none of the Base class fields are included.
        assertThat("Base class fields must not be present",
                fieldNames, not(hasItem("baseInt")));
        assertThat("Base class fields must not be present",
                fieldNames, not(hasItem("baseString")));
    }
}
