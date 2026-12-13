package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class)}.
 */
public class ReflectionUtils_getAllDeclaredFields_13_SBTest {

    // Simple class hierarchy to exercise field collection across super‑classes.
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static final double SUPER_CONST = 3.14;
    }

    static class SubClass extends SuperClass {
        private long subPrivate;
        public boolean subPublic;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Act: retrieve all declared fields for SubClass (including inherited ones)
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);

        // Assert: the result is non‑null and contains exactly the fields we expect
        assertNotNull("Returned field list must not be null", fields);

        Set<String> actualNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toSet());

        // ReflectionUtils.getAllDeclaredFields does not return static fields,
        // so we only expect the instance fields from the hierarchy.
        Set<String> expectedNames = new HashSet<>(Arrays.asList(
                "superPrivate",    // from SuperClass
                "superProtected", // from SuperClass
                "subPrivate",     // from SubClass
                "subPublic"        // from SubClass
        ));

        assertEquals("The set of field names does not match the expected set",
                     expectedNames, actualNames);
    }
}
