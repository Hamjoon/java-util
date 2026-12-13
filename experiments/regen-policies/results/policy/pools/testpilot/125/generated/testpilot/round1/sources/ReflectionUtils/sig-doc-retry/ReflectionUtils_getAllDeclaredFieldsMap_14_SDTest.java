package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SDTest {

    // Simple inheritance hierarchy with a name collision on field "value"
    static class Parent {
        private int value = 1;          // will be shadowed by Child
        protected String parentOnly = "p";
    }

    static class Child extends Parent {
        private int value = 2;          // shadows Parent.value
        public double extra = 3.14;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Predicate that accepts every field *except* the field that is not part of the test scenario
        Predicate<Field> acceptAllButParentOnly = f -> !"parentOnly".equals(f.getName());

        // Invoke the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, acceptAllButParentOnly);

        // Expected keys:
        // 1. "extra" – unique to Child
        // 2. "value" – simple name should refer to Child's field (child wins)
        // 3. fully‑qualified name for Parent's shadowed field
        String parentQualifiedKey = Parent.class.getName() + ".value";

        // Verify map size (3 entries)
        assertEquals("Map should contain three entries (extra, value, and qualified parent value)", 3, fieldMap.size());

        // Verify simple‑name mappings
        assertTrue("Map should contain key 'extra'", fieldMap.containsKey("extra"));
        assertTrue("Map should contain key 'value'", fieldMap.containsKey("value"));

        // Verify that 'extra' maps to Child.extra
        Field extraField = fieldMap.get("extra");
        assertEquals("Field 'extra' should be declared in Child", Child.class, extraField.getDeclaringClass());

        // Verify that simple 'value' maps to Child.value (shadowing)
        Field childValueField = fieldMap.get("value");
        assertEquals("Field 'value' should be declared in Child (shadowing parent)", Child.class, childValueField.getDeclaringClass());

        // Verify fully‑qualified parent field entry
        assertTrue("Map should contain fully‑qualified key for Parent's shadowed field", fieldMap.containsKey(parentQualifiedKey));
        Field parentValueField = fieldMap.get(parentQualifiedKey);
        assertEquals("Fully‑qualified field should be declared in Parent", Parent.class, parentValueField.getDeclaringClass());

        // Ensure the parent field is NOT present under the simple name "value"
        assertNotEquals("Parent's field must not be mapped to simple name 'value'",
                Parent.class, fieldMap.get("value").getDeclaringClass());
    }
}
