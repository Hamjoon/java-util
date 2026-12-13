package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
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
        java.util.function.BiPredicate<Class<?>, String> hasField = (declaring, name) ->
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

        // Only the user‑declared instance field should survive the filter
        assertEquals("Enum should expose only one field", 1, enumMap.size());
        Field enumField = enumMap.values().iterator().next();
        assertEquals("enumField", enumField.getName());
        assertEquals(MyEnum.class, enumField.getDeclaringClass());

        // Ensure internal enum fields are not present
        assertFalse("ENUM$VALUES should be filtered", enumMap.containsKey("ENUM$VALUES"));
        assertFalse("hash should be filtered", enumMap.containsKey("hash"));
        assertFalse("ordinal should be filtered", enumMap.containsKey("ordinal"));
        assertFalse("staticEnum should be filtered", enumMap.containsKey("staticEnum"));
    }
}
