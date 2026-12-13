package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBDUTest {

    // ----- Test fixtures ----------------------------------------------------
    static class SuperClass {
        int superField;
        static int staticSuperField;
    }

    static class SubClass extends SuperClass {
        private String subField;
        static String staticSubField;
    }

    enum MyEnum {
        A, B;
        // Groovy's metaClass field is not present here, but the enum also has
        // synthetic fields like "$VALUES" and "ENUM$VALUES" which should be filtered out.
    }

    // ----- Test -------------------------------------------------------------
    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act: obtain the field map for SubClass
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);

        // Assert: map contains the non‑static instance fields from both the subclass and its superclass
        assertThat("Map should contain exactly two entries", fieldMap.keySet(),
                containsInAnyOrder("superField", "subField"));
        assertTrue("superField should be present", fieldMap.containsKey("superField"));
        assertTrue("subField should be present", fieldMap.containsKey("subField"));

        // Verify that static fields are NOT present
        assertFalse("staticSuperField must be filtered out", fieldMap.containsKey("staticSuperField"));
        assertFalse("staticSubField must be filtered out", fieldMap.containsKey("staticSubField"));

        // Verify the actual Field objects correspond to the expected declaring classes
        assertEquals("superField should be declared in SuperClass",
                SuperClass.class, fieldMap.get("superField").getDeclaringClass());
        assertEquals("subField should be declared in SubClass",
                SubClass.class, fieldMap.get("subField").getDeclaringClass());

        // Additional check: enum class should contain the instance fields declared in java.lang.Enum
        // (namely 'name' and 'ordinal') and no static or synthetic fields.
        Map<String, Field> enumFieldMap = ReflectionUtils.getAllDeclaredFieldsMap(MyEnum.class);
        assertThat("Enum fields should contain only the instance fields from java.lang.Enum",
                enumFieldMap.keySet(), containsInAnyOrder("name", "ordinal"));
        assertEquals("name field should be declared in java.lang.Enum",
                Enum.class, enumFieldMap.get("name").getDeclaringClass());
        assertEquals("ordinal field should be declared in java.lang.Enum",
                Enum.class, enumFieldMap.get("ordinal").getDeclaringClass());
    }
}
