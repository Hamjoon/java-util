package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBDTest {

    // Simple inheritance hierarchy with a name collision on field "value"
    static class Parent {
        private int value;          // will be shadowed by Child
        private String parentOnly;  // unique to Parent
    }

    static class Child extends Parent {
        private int value;          // shadows Parent.value
        private String childOnly;   // unique to Child
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1️⃣  Retrieve all fields (no filtering) and verify collision handling
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);
        assertThat("Map should contain 4 entries (2 simple + 2 qualified)", allFields.keySet(), hasSize(4));

        // Simple name "value" must refer to the Child's field (child takes precedence)
        Field valueField = allFields.get("value");
        assertNotNull("Simple name 'value' should be present", valueField);
        assertEquals("Child's field should be returned for simple name 'value'",
                Child.class, valueField.getDeclaringClass());

        // Parent's shadowed field must be accessible via fully‑qualified key
        String parentQualifiedKey = Parent.class.getName() + ".value";
        Field parentValueField = allFields.get(parentQualifiedKey);
        assertNotNull("Qualified name for Parent's shadowed field should be present", parentValueField);
        assertEquals("Parent's field should be returned for qualified key",
                Parent.class, parentValueField.getDeclaringClass());

        // Unique fields should be present with simple names
        assertTrue("Parent's unique field should be present", allFields.containsKey("parentOnly"));
        assertTrue("Child's unique field should be present", allFields.containsKey("childOnly"));
        assertEquals(Parent.class, allFields.get("parentOnly").getDeclaringClass());
        assertEquals(Child.class, allFields.get("childOnly").getDeclaringClass());

        // 2️⃣  Apply a predicate filter (only fields whose name ends with "Only")
        Predicate<Field> onlyFilter = f -> f.getName().endsWith("Only");
        Map<String, Field> filtered = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, onlyFilter);
        assertThat("Filtered map should contain exactly the two 'Only' fields", filtered.keySet(),
                containsInAnyOrder("parentOnly", "childOnly"));
        assertEquals(Parent.class, filtered.get("parentOnly").getDeclaringClass());
        assertEquals(Child.class, filtered.get("childOnly").getDeclaringClass());

        // 3️⃣  Verify that null arguments produce IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null, f -> true);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getAllDeclaredFieldsMap(Child.class, null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
