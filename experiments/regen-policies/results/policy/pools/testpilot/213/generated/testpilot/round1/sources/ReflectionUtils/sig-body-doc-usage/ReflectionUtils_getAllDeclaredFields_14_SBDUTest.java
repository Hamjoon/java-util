package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_14_SBDUTest {

    // Simple inheritance hierarchy with static and instance fields
    static class BaseClass {
        private int baseInstance;
        @SuppressWarnings("unused")
        private static String baseStatic = "base";
    }

    static class SubClass extends BaseClass {
        protected double subInstance;
        @SuppressWarnings("unused")
        private static final int SUB_STATIC = 42;
    }

    // Enum with an instance field; static enum constants and Enum base fields should be filtered out
    enum MyEnum {
        A, B;
        private int enumValue;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- Test inheritance handling and static‑field exclusion -----
        List<Field> subFields = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        Set<String> subNames = subFields.stream()
                                         .map(Field::getName)
                                         .collect(Collectors.toSet());

        // Instance fields from both subclass and superclass must be present
        assertTrue("Should contain baseInstance from BaseClass", subNames.contains("baseInstance"));
        assertTrue("Should contain subInstance from SubClass", subNames.contains("subInstance"));

        // Static fields must be filtered out
        assertFalse("Should NOT contain baseStatic (static)", subNames.contains("baseStatic"));
        assertFalse("Should NOT contain SUB_STATIC (static)", subNames.contains("SUB_STATIC"));

        // ----- Test enum handling and default filter exclusions -----
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(MyEnum.class);
        Set<String> enumNames = enumFields.stream()
                                          .map(Field::getName)
                                          .collect(Collectors.toSet());

        // The custom instance field should be present
        assertTrue("Enum should contain its own instance field enumValue", enumNames.contains("enumValue"));

        // Enum constants (static) and internal Enum fields must be filtered out
        assertFalse("Enum constants (A, B) are static and should be filtered", enumNames.contains("A"));
        assertFalse("Enum constants (A, B) are static and should be filtered", enumNames.contains("B"));
        assertFalse("Enum base field 'ordinal' should be filtered", enumNames.contains("ordinal"));
        assertFalse("Enum base field 'hash' should be filtered", enumNames.contains("hash"));
    }
}
