package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFields_5_STest {

    @Test
    public void testGetDeepDeclaredFields() {
        // ----- arrange -------------------------------------------------------
        class Base {
            private int baseField;
            protected String protectedField;
            public static final double CONST = 3.14;
        }

        class Derived extends Base {
            private long derivedField;
        }

        // ----- act -----------------------------------------------------------
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(Derived.class);

        // ----- assert --------------------------------------------------------
        assertNotNull("Resulting collection must not be null", fields);

        // collect field names for easy verification
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Expected fields: the three declared in Base and the one declared in Derived
        assertEquals("Unexpected number of deep declared fields", 4, fieldNames.size());
        assertTrue("Missing field 'baseField' from superclass", fieldNames.contains("baseField"));
        assertTrue("Missing field 'protectedField' from superclass", fieldNames.contains("protectedField"));
        assertTrue("Missing static field 'CONST' from superclass", fieldNames.contains("CONST"));
        assertTrue("Missing field 'derivedField' from subclass", fieldNames.contains("derivedField"));
    }
}
