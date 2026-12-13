package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_STest {

    // Base class with several fields, including a duplicate name.
    static class Base {
        public int basePublic;
        private String basePrivate;
        protected double baseProtected;
        static long baseStatic;
        public int duplicate; // will be hidden by Derived.duplicate
    }

    // Derived class that extends Base and also defines a field with the same name as in Base.
    static class Derived extends Base {
        public boolean derivedPublic;
        private char derivedPrivate;
        static final int DERIVED_CONST = 5;
        public int duplicate; // hides Base.duplicate
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1️⃣ Retrieve **all** declared fields (no filtering)
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(Derived.class, f -> true);

        // Expected field count:
        // Base: basePublic, basePrivate, baseProtected, baseStatic, duplicate
        // Derived: derivedPublic, derivedPrivate, DERIVED_CONST, duplicate (hides Base.duplicate)
        // Because the utility renames colliding fields with the declaring class name,
        // we get 9 entries (the hidden Base.duplicate appears as "Base.duplicate").
        assertEquals("Map should contain 9 distinct entries (including renamed duplicate)", 9, allFields.size());

        // The "duplicate" entry must refer to the field declared in Derived, not Base
        Field duplicateField = allFields.get("duplicate");
        assertNotNull("Duplicate field should be present under the simple name", duplicateField);
        assertEquals("Duplicate field should be the one from Derived",
                Derived.class, duplicateField.getDeclaringClass());

        // The hidden Base duplicate should be present under a renamed key
        Field baseDuplicate = allFields.get("Base.duplicate");
        assertNotNull("Base duplicate field should be present under the renamed key", baseDuplicate);
        assertEquals("Base duplicate field should be the one from Base",
                Base.class, baseDuplicate.getDeclaringClass());

        // 2️⃣ Retrieve only **non‑static** fields using a predicate
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> nonStaticFields = ReflectionUtils.getAllDeclaredFieldsMap(Derived.class, nonStatic);

        // Static fields are: Base.baseStatic and Derived.DERIVED_CONST → 2 static fields
        // Therefore we expect 9 – 2 = 7 non‑static fields
        assertEquals("Map should contain 7 non‑static fields", 7, nonStaticFields.size());

        // Ensure static fields are indeed filtered out
        assertFalse("baseStatic should be filtered out", nonStaticFields.containsKey("baseStatic"));
        assertFalse("DERIVED_CONST should be filtered out", nonStaticFields.containsKey("DERIVED_CONST"));

        // The "duplicate" entry should still refer to Derived's field
        Field dupNonStatic = nonStaticFields.get("duplicate");
        assertNotNull("Duplicate field should still be present after filtering", dupNonStatic);
        assertEquals("Duplicate field after filtering should still be from Derived",
                Derived.class, dupNonStatic.getDeclaringClass());

        // The hidden Base duplicate should also be present (still non‑static)
        Field baseDupNonStatic = nonStaticFields.get("Base.duplicate");
        assertNotNull("Base duplicate field should still be present after filtering", baseDupNonStatic);
        assertEquals("Base duplicate field after filtering should still be from Base",
                Base.class, baseDupNonStatic.getDeclaringClass());
    }
}
