package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_14_STest {

    // A simple inheritance hierarchy with fields of different visibility and a static field.
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public double superPublic;
        static long superStatic;
    }

    static class SubClass extends SuperClass {
        private char subPrivate;
        protected boolean subProtected;
        public byte subPublic;
        static short subStatic;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Exercise the method under test
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);

        // Convert the list of Fields to a Set of field names for easy assertions
        Set<String> fieldNames = fields.stream()
                                       .map(Field::getName)
                                       .collect(Collectors.toSet());

        // Expected field names from both SubClass and SuperClass (including static fields)
        assertThat(fieldNames, hasItems(
                "subPrivate",
                "subProtected",
                "subPublic",
                "subStatic",
                "superPrivate",
                "superProtected",
                "superPublic",
                "superStatic"
        ));

        // Verify that the total number of fields matches the expectation (8 fields)
        assertEquals(8, fields.size());

        // Ensure that each returned Field is indeed declared in the correct class
        for (Field f : fields) {
            assertTrue(f.getDeclaringClass() == SubClass.class || f.getDeclaringClass() == SuperClass.class);
        }
    }
}
