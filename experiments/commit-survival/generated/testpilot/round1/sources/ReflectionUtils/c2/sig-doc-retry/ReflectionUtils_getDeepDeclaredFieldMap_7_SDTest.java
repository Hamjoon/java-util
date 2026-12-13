package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SDTest {

    // Simple inheritance hierarchy with a shadowed field name.
    static class Base {
        private int baseField;
        protected String protectedField;
        public double publicField;
        private int shadow;          // will be shadowed in SubClass
    }

    static class SubClass extends Base {
        private long subField;
        private int shadow;          // shadows Base.shadow
    }

    @Test
    public void testGetDeepDeclaredFieldMap() throws Exception {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);

        // Basic sanity checks
        assertNotNull(fieldMap);
        // The exact size may vary depending on the ReflectionUtils implementation
        // (e.g., it might include synthetic fields).  We only require that the
        // expected logical fields are present.
        assertTrue("Map should contain at least the expected fields", fieldMap.size() >= 5);

        // Fields declared in Base
        assertSame(Base.class.getDeclaredField("baseField"), fieldMap.get("baseField"));
        assertSame(Base.class.getDeclaredField("protectedField"), fieldMap.get("protectedField"));
        assertSame(Base.class.getDeclaredField("publicField"), fieldMap.get("publicField"));

        // Field declared in SubClass
        assertSame(SubClass.class.getDeclaredField("subField"), fieldMap.get("subField"));

        // Shadowed field – the entry should refer to SubClass's declaration, not Base's
        assertSame(SubClass.class.getDeclaredField("shadow"), fieldMap.get("shadow"));
    }
}
