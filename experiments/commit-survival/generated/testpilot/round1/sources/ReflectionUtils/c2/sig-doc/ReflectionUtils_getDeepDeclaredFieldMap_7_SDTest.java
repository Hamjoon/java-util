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

        // Assert map contains exactly the fields we expect (5 total)
        assertNotNull(fieldMap);
        assertEquals(5, fieldMap.size());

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
