package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SDUTest {

    // ----- Helper types for the test -----------------------------------------

    /** Simple base class with a mix of instance and static fields. */
    static class Base {
        protected int baseField;
        private static String staticBase;
    }

    /** Subclass that adds its own fields and hides a field from the base class. */
    static class Sub extends Base {
        private String subField;
        private static int staticSub;
        // Hide the base field with a new declaration of the same name.
        private long baseField;
    }

    /** Enum with a non‑static field (should be kept) and the usual synthetic fields (should be filtered). */
    enum MyEnum {
        ONE(1), TWO(2);
        private final int value;
        MyEnum(int v) { this.value = v; }
    }

    // ----- The single test method ---------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1. Verify normal class hierarchy handling (instance fields only, static excluded)
        Map<String, Field> subMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);
        assertNotNull("Map must not be null", subMap);
        assertEquals("Map should contain exactly three entries (including hidden field)", 3, subMap.size());

        // ---- Verify presence of the three instance fields (including the hidden one) ----
        // The map key may be qualified (e.g., "Base.baseField") when a name clash exists,
        // therefore we locate the fields by their Field objects rather than by the raw key string.

        // baseField declared in Base
        assertTrue("Map must contain the Base's baseField",
                subMap.values().stream()
                        .anyMatch(f -> f.getName().equals("baseField") && f.getDeclaringClass() == Base.class));

        // baseField declared in Sub (the hidden field)
        assertTrue("Map must contain the Sub's hidden baseField",
                subMap.values().stream()
                        .anyMatch(f -> f.getName().equals("baseField") && f.getDeclaringClass() == Sub.class));

        // subField declared in Sub
        assertTrue("Map must contain Sub's subField",
                subMap.values().stream()
                        .anyMatch(f -> f.getName().equals("subField") && f.getDeclaringClass() == Sub.class));

        // ---- Ensure static fields are not present ----
        assertFalse("Static field from Base must be filtered out",
                subMap.keySet().stream().anyMatch(k -> k.contains("staticBase")));
        assertFalse("Static field from Sub must be filtered out",
                subMap.keySet().stream().anyMatch(k -> k.contains("staticSub")));

        // ---- Verify the declaring class of each entry (using the qualified key when present) ----
        // The key for the hidden field is expected to be qualified with the declaring class name.
        // Find the exact keys for the three fields to assert their declaring classes.

        // key for Base.baseField (may be "baseField" or "Base.baseField")
        String baseKey = subMap.entrySet().stream()
                .filter(e -> e.getValue().getDeclaringClass() == Base.class)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Base.baseField key not found"));
        assertEquals("Base.baseField should be declared in Base", Base.class, subMap.get(baseKey).getDeclaringClass());

        // key for Sub.subField (should be plain "subField")
        String subFieldKey = subMap.entrySet().stream()
                .filter(e -> e.getValue().getName().equals("subField"))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new AssertionError("subField key not found"));
        assertEquals("subField should be declared in Sub", Sub.class, subMap.get(subFieldKey).getDeclaringClass());

        // key for Sub.baseField (hidden field) – expected to be qualified, e.g., "Sub.baseField"
        String hiddenKey = subMap.entrySet().stream()
                .filter(e -> e.getValue().getDeclaringClass() == Sub.class && e.getValue().getName().equals("baseField"))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Hidden Sub.baseField key not found"));
        assertEquals("Hidden baseField should be declared in Sub", Sub.class, subMap.get(hiddenKey).getDeclaringClass());

        // 2. Verify enum handling – non‑static field kept, synthetic/enum fields filtered
        Map<String, Field> enumMap = ReflectionUtils.getAllDeclaredFieldsMap(MyEnum.class);
        assertNotNull("Enum map must not be null", enumMap);

        // The only user‑defined field is "value"
        assertTrue("Enum map should contain the user‑defined field 'value'",
                enumMap.containsKey("value"));
        assertEquals("Field 'value' must be declared in MyEnum",
                MyEnum.class, enumMap.get("value").getDeclaringClass());

        // Synthetic/enum fields must be filtered out
        assertFalse("Synthetic field 'hash' must be filtered out",
                enumMap.containsKey("hash"));
        assertFalse("Synthetic field 'ordinal' must be filtered out",
                enumMap.containsKey("ordinal"));
        assertFalse("Synthetic field '$VALUES' (or 'ENUM$VALUES') must be filtered out",
                enumMap.keySet().stream().anyMatch(k -> k.contains("VALUES")));
    }
}
