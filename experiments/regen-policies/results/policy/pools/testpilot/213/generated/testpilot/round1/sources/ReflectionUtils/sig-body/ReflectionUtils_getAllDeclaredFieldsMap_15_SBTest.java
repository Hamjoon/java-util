package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBTest {

    // Superclass with a field that will be duplicated in the subclass
    public static class SuperClass {
        private int dup;               // duplicated field name
        public String superField;      // unique field
    }

    // Subclass that also declares a field with the same name as in SuperClass
    public static class SubClass extends SuperClass {
        private int dup;               // duplicated field name (declared in subclass)
        protected double subField;     // unique field
    }

    @Test
    public void testGetAllDeclaredFieldsMap() throws Exception {
        // --------------------------------------------------------------------
        // 1. Retrieve *all* declared fields (no filtering)
        // --------------------------------------------------------------------
        Predicate<Field> acceptAll = f -> true;
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, acceptAll);

        // Expected number of fields: 4 (dup from SubClass, dup from SuperClass, superField, subField)
        assertEquals("Map should contain four entries", 4, allFields.size());

        // Simple name for the field declared in the subclass
        assertTrue("Map should contain key 'dup' for subclass field", allFields.containsKey("dup"));
        // Qualified name for the field declared in the superclass (same simple name)
        String qualifiedDupKey = SuperClass.class.getName() + ".dup";
        assertTrue("Map should contain qualified key for superclass field", allFields.containsKey(qualifiedDupKey));
        // Unique fields
        assertTrue("Map should contain key 'superField'", allFields.containsKey("superField"));
        assertTrue("Map should contain key 'subField'", allFields.containsKey("subField"));

        // Verify that the Field objects are the exact ones declared in each class
        Field subDupField = SubClass.class.getDeclaredField("dup");
        Field superDupField = SuperClass.class.getDeclaredField("dup");
        assertSame("Field for key 'dup' should be the subclass's field", subDupField, allFields.get("dup"));
        assertSame("Field for qualified key should be the superclass's field", superDupField, allFields.get(qualifiedDupKey));

        // --------------------------------------------------------------------
        // 2. Retrieve only fields of type int (filtering)
        // --------------------------------------------------------------------
        Predicate<Field> intOnly = f -> f.getType() == int.class;
        Map<String, Field> intFields = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, intOnly);

        // Only the two 'dup' fields are of type int
        assertEquals("Map should contain two int fields", 2, intFields.size());
        assertTrue("Map should contain key 'dup' for subclass int field", intFields.containsKey("dup"));
        assertTrue("Map should contain qualified key for superclass int field", intFields.containsKey(qualifiedDupKey));
        assertSame("Qualified int field should be the superclass's field", superDupField, intFields.get(qualifiedDupKey));
    }
}
