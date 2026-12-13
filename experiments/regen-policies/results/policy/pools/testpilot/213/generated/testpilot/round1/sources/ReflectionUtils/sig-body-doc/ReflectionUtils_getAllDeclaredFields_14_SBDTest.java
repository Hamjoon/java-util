package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_14_SBDTest {

    // ----- Test hierarchy ----------------------------------------------------
    static class Base {
        private int baseInstance;
        protected String baseProtected;
        public static int baseStatic;
        private transient long baseTransient;
    }

    static class Derived extends Base {
        private double derivedInstance;
        private static final String DERIVED_STATIC_FINAL = "CONST";
        private static int staticField;
        private MyEnum enumField;

        enum MyEnum { A, B }
    }

    // ----- The test ---------------------------------------------------------
    @Test
    public void testGetAllDeclaredFields() {
        // 1) verify IllegalArgumentException for null argument
        try {
            ReflectionUtils.getAllDeclaredFields(null);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 2) retrieve fields for the Derived class
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class);
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Expected instance fields (including inherited) – static and internal enum fields must be absent
        Set<String> expected = Set.of(
                "derivedInstance",
                "enumField",
                "baseInstance",
                "baseProtected",
                "baseTransient"
        );

        // The result must contain exactly the expected names
        assertEquals("Field set does not match expected instance fields", expected, fieldNames);
    }
}
