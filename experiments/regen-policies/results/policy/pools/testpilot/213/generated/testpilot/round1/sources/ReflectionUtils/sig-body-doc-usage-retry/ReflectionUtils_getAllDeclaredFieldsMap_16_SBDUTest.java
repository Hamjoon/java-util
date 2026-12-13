package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SBDUTest {

    // -------------------------------------------------------------------------
    // Helper types used by the test
    // -------------------------------------------------------------------------

    /** Simple base class with a mix of instance and static fields. */
    static class Base {
        protected int baseField;
        private static String staticBase;   // should be filtered out
        int dup;                            // will be hidden by Sub
    }

    /** Sub‑class that inherits from Base and redeclares a field name. */
    static class Sub extends Base {
        private String subField;
        private static int staticSub;       // should be filtered out
        String dup;                         // hides Base.dup
    }

    /** Enum used to verify that internal enum fields are filtered. */
    enum MyEnum {
        A, B;

        private int enumField;            // should be present
        private static int staticEnum;    // should be filtered out
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // ----- Test with a normal class hierarchy (Sub) -----------------------
        Map<String, Field> subMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);

        // Expected fields: baseField, subField, Base.dup, Sub.dup
        // (staticBase, staticSub must be absent)
        assertEquals("Unexpected number of fields for Sub", 4, subMap.size());

        // Helper to locate a field by its declaring class and name
        BiPredicate<Class<?>, String> hasField = (declaring, name) ->
                subMap.values().stream()
                        .anyMatch(f -> f.getDeclaringClass() == declaring && f.getName().equals(name));

        // Instance fields must be present
        assertTrue("baseField missing", hasField.test(Base.class, "baseField"));
        assertTrue("subField missing", hasField.test(Sub.class, "subField"));
        assertTrue("Base.dup missing", hasField.test(Base.class, "dup"));
        assertTrue("Sub.dup missing", hasField.test(Sub.class, "dup"));

        // Static fields must be filtered out
        assertFalse("staticBase should be filtered", hasField.test(Base.class, "staticBase"));
        assertFalse("staticSub should be filtered", hasField.test(Sub.class, "staticSub"));

        // Verify that the map keys are either the simple name or a fully‑qualified name
        Set<String> keys = subMap.keySet();

        // There must be exactly one simple‑name key that is not duplicated
        assertTrue("Key for baseField missing", keys.contains("baseField"));
        assertTrue("Key for subField missing", keys.contains("subField"));

        // For the duplicated name "dup" we expect a qualified key (contains a dot)
        long dupKeyCount = keys.stream().filter(k -> k.equals("dup")).count();
        assertEquals("Simple name 'dup' should appear only once (the subclass hides the superclass)", 1, dupKeyCount);
        long qualifiedDupCount = keys.stream().filter(k -> k.contains(".dup")).count();
        assertEquals("Qualified key for duplicated field missing", 1, qualifiedDupCount);

        // ----- Test with an enum (MyEnum) ------------------------------------
        Map<String, Field> enumMap = ReflectionUtils.getAllDeclaredFieldsMap(MyEnum.class);

        // Compute the expected number of fields: non‑static, non‑synthetic fields declared directly in MyEnum
        long expectedEnumFieldCount = java.util.Arrays.stream(MyEnum.class.getDeclaredFields())
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .filter(f -> !f.isSynthetic())
                .count();

        assertEquals("Enum field count mismatch", expectedEnumFieldCount, enumMap.size());

        // The only user‑declared instance field should be present
        Field enumField = enumMap.values().stream()
                .filter(f -> f.getName().equals("enumField"))
                .findFirst()
                .orElse(null);
        assertNotNull("enumField should be present", enumField);
        assertEquals("enumField", enumField.getName());
        assertEquals(MyEnum.class, enumField.getDeclaringClass());

        // Ensure static fields are filtered out
        assertFalse("staticEnum should be filtered", enumMap.containsKey("staticEnum"));

        // Ensure any synthetic or internal enum fields are not present
        Set<String> enumKeys = enumMap.keySet();
        assertTrue("No enum keys should contain '$' (synthetic)", enumKeys.stream().noneMatch(k -> k.contains("$")));
        assertFalse("ENUM$VALUES should be filtered", enumKeys.contains("ENUM$VALUES"));
        assertFalse("hash should be filtered", enumKeys.contains("hash"));
        assertFalse("ordinal should be filtered", enumKeys.contains("ordinal"));
    }
}
