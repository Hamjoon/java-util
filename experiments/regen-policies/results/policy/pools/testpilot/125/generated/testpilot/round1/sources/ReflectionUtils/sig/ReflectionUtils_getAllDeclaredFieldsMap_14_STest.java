package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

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

        // Expected distinct field names:
        // basePublic, basePrivate, baseProtected, baseStatic, duplicate (from Derived),
        // derivedPublic, derivedPrivate, DERIVED_CONST  → 8 entries
        assertEquals("Map should contain 8 distinct field names", 8, allFields.size());

        // The "duplicate" entry must refer to the field declared in Derived, not Base
        Field duplicateField = allFields.get("duplicate");
        assertNotNull("Duplicate field should be present", duplicateField);
        assertEquals("Duplicate field should be the one from Derived",
                Derived.class, duplicateField.getDeclaringClass());

        // 2️⃣ Retrieve only **non‑static** fields using a predicate
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> nonStaticFields = ReflectionUtils.getAllDeclaredFieldsMap(Derived.class, nonStatic);

        // Static fields are: Base.baseStatic and Derived.DERIVED_CONST → 2 static fields
        // Therefore we expect 8 – 2 = 6 non‑static fields
        assertEquals("Map should contain 6 non‑static fields", 6, nonStaticFields.size());

        // Ensure static fields are indeed filtered out
        assertFalse("baseStatic should be filtered out", nonStaticFields.containsKey("baseStatic"));
        assertFalse("DERIVED_CONST should be filtered out", nonStaticFields.containsKey("DERIVED_CONST"));

        // The "duplicate" entry should still refer to Derived's field
        Field dupNonStatic = nonStaticFields.get("duplicate");
        assertNotNull("Duplicate field should still be present after filtering", dupNonStatic);
        assertEquals("Duplicate field after filtering should still be from Derived",
                Derived.class, dupNonStatic.getDeclaringClass());
    }
}
