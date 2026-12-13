package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_SBTest {

    // Simple class hierarchy to exercise field lookup in super‑classes and the target class itself
    static class Base {
        private int baseField;
        protected String protectedField;
    }

    static class Derived extends Base {
        public double derivedField;
    }

    @Test
    public void testGetField() {
        // ----- positive cases -------------------------------------------------
        // field declared directly in the target class
        Field derived = ReflectionUtils.getField(Derived.class, "derivedField");
        assertNotNull("derivedField should be found", derived);
        assertEquals("derivedField", derived.getName());
        assertEquals(double.class, derived.getType());

        // private field declared in a superclass
        Field base = ReflectionUtils.getField(Derived.class, "baseField");
        assertNotNull("baseField (in superclass) should be found", base);
        assertEquals("baseField", base.getName());
        assertEquals(int.class, base.getType());

        // protected field declared in a superclass
        Field protectedFld = ReflectionUtils.getField(Derived.class, "protectedField");
        assertNotNull("protectedField (in superclass) should be found", protectedFld);
        assertEquals("protectedField", protectedFld.getName());
        assertEquals(String.class, protectedFld.getType());

        // ----- negative case --------------------------------------------------
        Field missing = ReflectionUtils.getField(Derived.class, "doesNotExist");
        assertNull("Non‑existent field should return null", missing);

        // ----- null‑argument validation ----------------------------------------
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected an exception when class argument is null");
        } catch (Exception e) {
            // Convention.throwIfNull likely throws IllegalArgumentException or NullPointerException
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        try {
            ReflectionUtils.getField(Derived.class, null);
            fail("Expected an exception when fieldName argument is null");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
