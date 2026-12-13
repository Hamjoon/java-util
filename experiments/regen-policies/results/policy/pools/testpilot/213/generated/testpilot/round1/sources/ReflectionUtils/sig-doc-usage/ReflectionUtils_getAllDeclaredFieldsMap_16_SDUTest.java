package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SDUTest {

    // ----- Helper types for the test -----------------------------------------

    /** Simple base class with a mix of instance and static fields. */
    static class Base {
        protected int baseField;
        private static String staticBase;
    }

    /** Subclass that adds its own fields and hides a field from the base class. */
    static class Sub extends Base {
        private String subField;
        private static int staticSub;
        // Hide the base field with a new declaration of the same name.
        private long baseField;
    }

    /** Enum with a non‑static field (should be kept) and the usual synthetic fields (should be filtered). */
    enum MyEnum {
        ONE(1), TWO(2);
        private final int value;
        MyEnum(int v) { this.value = v; }
    }

    // ----- The single test method ---------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1. Verify normal class hierarchy handling (instance fields only, static excluded)
        Map<String, Field> subMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);
        assertNotNull("Map must not be null", subMap);

        // Expected keys: the instance field from Base, the instance field from Sub,
        // and the hidden field from Sub (qualified to avoid collision).
        assertThat("Map should contain exactly three entries (including hidden field)",
                subMap.keySet(), containsInAnyOrder(
                        "baseField",                 // from Base
                        "subField",                  // from Sub
                        "Sub.baseField"              // hidden field from Sub, qualified name
                ));

        // Ensure static fields are not present
        assertFalse("Static field from Base must be filtered out",
                subMap.containsKey("staticBase"));
        assertFalse("Static field from Sub must be filtered out",
                subMap.containsKey("staticSub"));

        // Verify the declaring class of each entry
        assertEquals("baseField should be declared in Base",
                Base.class, subMap.get("baseField").getDeclaringClass());
        assertEquals("subField should be declared in Sub",
                Sub.class, subMap.get("subField").getDeclaringClass());
        assertEquals("Hidden baseField should be declared in Sub",
                Sub.class, subMap.get("Sub.baseField").getDeclaringClass());

        // 2. Verify enum handling – non‑static field kept, synthetic/enum fields filtered
        Map<String, Field> enumMap = ReflectionUtils.getAllDeclaredFieldsMap(MyEnum.class);
        assertNotNull("Enum map must not be null", enumMap);

        // The only user‑defined field is "value"
        assertTrue("Enum map should contain the user‑defined field 'value'",
                enumMap.containsKey("value"));
        assertEquals("Field 'value' must be declared in MyEnum",
                MyEnum.class, enumMap.get("value").getDeclaringClass());

        // Synthetic/enum fields must be filtered out
        assertFalse("Synthetic field 'hash' must be filtered out",
                enumMap.containsKey("hash"));
        assertFalse("Synthetic field 'ordinal' must be filtered out",
                enumMap.containsKey("ordinal"));
        assertFalse("Synthetic field '$VALUES' (or 'ENUM$VALUES') must be filtered out",
                enumMap.keySet().stream().anyMatch(k -> k.contains("VALUES")));
    }
}
