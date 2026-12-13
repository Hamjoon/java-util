package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_14_SUTest {

    // Simple inheritance hierarchy for testing
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public boolean superPublic;
    }

    static class SubClass extends SuperClass {
        public double subPublic;
        static long subStatic;          // static fields are *not* returned by getAllDeclaredFields
        private char subPrivate;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Exercise the method under test
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(SubClass.class);

        // Collect field names for easy verification
        Set<String> fieldNames = allFields.stream()
                                          .map(Field::getName)
                                          .collect(Collectors.toSet());

        // Expected field names (static fields are omitted because the utility does not return them)
        List<String> expected = Arrays.asList(
                "subPublic",
                "subPrivate",
                "superPrivate",
                "superProtected",
                "superPublic"
        );

        // Verify that we have exactly the expected number of distinct fields
        assertEquals("Unexpected number of fields returned", expected.size(), fieldNames.size());

        // Verify that every expected field name is present
        assertTrue("Missing expected fields: " + expected,
                fieldNames.containsAll(expected));

        // Ensure that fields from the subclass appear before those from the superclass
        // (the implementation of ReflectionUtils returns fields in hierarchy order)
        int subIndex = -1;
        int superIndex = -1;
        for (int i = 0; i < allFields.size(); i++) {
            Class<?> declaring = allFields.get(i).getDeclaringClass();
            if (declaring == SubClass.class && subIndex == -1) {
                subIndex = i;
            } else if (declaring == SuperClass.class && superIndex == -1) {
                superIndex = i;
            }
        }
        assertTrue("Subclass fields should appear before superclass fields",
                subIndex != -1 && superIndex != -1 && subIndex < superIndex);
    }
}
