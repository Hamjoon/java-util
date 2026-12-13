package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SDTest {

    // ----- Test fixture ----------------------------------------------------
    static class Super {
        private int    privateSuper;
        protected String protectedSuper;
        public double   publicSuper;
        int            packageSuper;
        static int     staticSuper;
    }

    static class Sub extends Super {
        private long   privateSub;
        protected char protectedSub;
        public boolean publicSub;
        int            packageSub;
        static long    staticSub;
        // hide a field from Super
        public int      publicSuper;
    }

    // ----- Test ------------------------------------------------------------
    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(Sub.class);

        // Assert that all expected field names are present (allowing extra entries such as
        // a qualified name for the hidden field)
        assertThat(fieldMap.keySet(),
                hasItems(
                        "privateSuper", "protectedSuper", "publicSuper", "packageSuper", "staticSuper",
                        "privateSub",   "protectedSub",   "publicSub",   "packageSub",   "staticSub"
                ));

        // Verify that a hidden field resolves to the subclass declaration
        Field publicSuperField = fieldMap.get("publicSuper");
        assertNotNull("publicSuper field should be present", publicSuperField);
        assertEquals("The 'publicSuper' entry should refer to the field declared in Sub",
                Sub.class, publicSuperField.getDeclaringClass());

        // Verify that static fields are also included
        assertTrue("staticSuper should be present", fieldMap.containsKey("staticSuper"));
        assertTrue("staticSub should be present",   fieldMap.containsKey("staticSub"));
        assertTrue("staticSuper field must be static",
                java.lang.reflect.Modifier.isStatic(fieldMap.get("staticSuper").getModifiers()));
        assertTrue("staticSub field must be static",
                java.lang.reflect.Modifier.isStatic(fieldMap.get("staticSub").getModifiers()));

        // Verify that private fields from both levels are present
        assertEquals("privateSuper should be declared in Super",
                Super.class, fieldMap.get("privateSuper").getDeclaringClass());
        assertEquals("privateSub should be declared in Sub",
                Sub.class,   fieldMap.get("privateSub").getDeclaringClass());
    }
}
