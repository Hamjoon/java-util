package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_14_SBUTest {

    // ----- Test hierarchy -------------------------------------------------
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        protected double superProtected;
        static long superStatic;
    }

    static class SubClass extends SuperClass {
        public boolean subPublic;
        protected char subProtected;
        private byte subPrivate;
        static float subStatic;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Act
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);

        // Assert basic contract
        assertNotNull("Returned field list must not be null", fields);
        assertFalse("Returned field list must contain elements", fields.isEmpty());

        // Collect field names for easy comparison
        Set<String> actualNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toSet());

        // The utility method does not return static fields, so we only expect the
        // instance fields from both the subclass and its superclass.
        Set<String> expectedNames = new HashSet<>(Arrays.asList(
                "superPublic", "superPrivate", "superProtected",
                "subPublic", "subProtected", "subPrivate"
        ));

        assertEquals("All declared instance fields from the class hierarchy should be returned",
                     expectedNames, actualNames);
    }
}
