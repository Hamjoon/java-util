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

        // Assert: only the non‑static fields declared in Derived are present.
        // ReflectionUtils.getDeclaredFields filters out static fields, so we expect a single field.
        assertThat("Derived should have exactly 1 declared (non‑static) field", fields, hasSize(1));

        // Extract the field names for easier verification.
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .toList();

        // Verify that the expected field name is present.
        assertThat("Declared field names should match those defined in Derived",
                fieldNames, containsInAnyOrder("derivedDouble"));

        // Additionally, ensure that none of the Base class fields are included.
        assertThat("Base class fields must not be present",
                fieldNames, not(hasItem("baseInt")));
        assertThat("Base class fields must not be present",
                fieldNames, not(hasItem("baseString")));
    }
}
