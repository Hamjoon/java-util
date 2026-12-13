package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class)}.
 */
public class ReflectionUtils_getAllDeclaredFields_13_STest {

    /** Simple inheritance hierarchy used for the test. */
    static class Base {
        private int baseInt;
        protected String baseString;
        public static final double BASE_CONST = 3.14;
    }

    static class Sub extends Base {
        public long subLong;
        private static boolean subFlag;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Act: obtain all declared fields for Sub, including those inherited from Base.
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Sub.class);

        // Collect the field names for easier assertions.
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Expected field names (order is not guaranteed).
        assertThat(fieldNames, Matchers.containsInAnyOrder(
                "subLong",      // declared in Sub
                "subFlag",      // declared in Sub (static)
                "baseInt",      // declared in Base (private)
                "baseString",   // declared in Base (protected)
                "BASE_CONST"    // declared in Base (static)
        ));

        // Verify the total number of fields matches the expectation (no duplicates, no extra fields).
        assertEquals("Exactly five fields should be returned", 5, fields.size());
    }
}
