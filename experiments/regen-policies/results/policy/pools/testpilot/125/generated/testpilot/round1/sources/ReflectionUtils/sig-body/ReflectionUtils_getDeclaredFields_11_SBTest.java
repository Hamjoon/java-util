package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

public class ReflectionUtils_getDeclaredFields_11_SBTest {

    // Base class with both instance and static fields
    static class Base {
        private int baseField;
        private static int staticBase;
    }

    // Derived class adds its own instance, static and transient fields
    static class Derived extends Base {
        private String derivedField;
        private static String staticDerived;
        transient double transientField;
    }

    @Test
    public void testGetDeclaredFields() {
        // Invoke the method under test
        List<Field> fields = ReflectionUtils.getDeclaredFields(Derived.class);

        // Basic sanity checks
        assertNotNull("Returned field list should not be null", fields);
        // The default filter should exclude static and transient fields,
        // and only return fields declared directly in Derived (not inherited)
        assertEquals("Only one eligible field should be returned", 1, fields.size());

        Field field = fields.get(0);
        assertEquals("The returned field should be 'derivedField'", "derivedField", field.getName());
        assertFalse("The field should not be static", Modifier.isStatic(field.getModifiers()));
        assertFalse("The field should not be transient", Modifier.isTransient(field.getModifiers()));
    }
}
