package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_13_SDUTest {

    // ----- Test hierarchy -------------------------------------------------
    static class Base {
        private int baseField;
        protected static String staticBase;
        public final double finalBase = 0.0;
    }

    static class Derived extends Base {
        public String derivedField;
        private static int staticDerived;
    }

    // ----- Test method ----------------------------------------------------
    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣  Filter out static fields – we expect only the three instance fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class, nonStatic);

        // 2️⃣  Verify count and order (sub‑class fields first, then super‑class fields)
        assertEquals("Unexpected number of fields returned", 3, fields.size());
        assertEquals("derivedField", fields.get(0).getName());
        assertEquals("baseField",   fields.get(1).getName());
        assertEquals("finalBase",   fields.get(2).getName());

        // 3️⃣  The returned list must be unmodifiable
        try {
            fields.add(null);
            fail("List should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // 4️⃣  Null class argument → IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // ok
        }

        // 5️⃣  Null predicate argument → IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(Derived.class, null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }
}
