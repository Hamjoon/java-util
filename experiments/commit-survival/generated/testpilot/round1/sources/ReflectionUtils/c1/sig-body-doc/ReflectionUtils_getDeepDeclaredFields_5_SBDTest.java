package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getDeepDeclaredFields_5_SBDTest {

    // Superclass with a mix of field modifiers
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        static int superStatic;
        transient long superTransient;
    }

    // Subclass adds its own fields
    static class SubClass extends SuperClass {
        protected double subPublic;
        private boolean subPrivate;
        static String subStatic;
        transient char subTransient;
    }

    // Non‑static inner class (creates a synthetic this$0 field)
    class InnerClass extends SubClass {
        int innerField;
    }

    @Test
    public void testGetDeepDeclaredFields() throws Exception {
        // Expected fields (non‑static, non‑transient, non‑synthetic)
        Field fSuperPublic   = SuperClass.class.getDeclaredField("superPublic");
        Field fSuperPrivate  = SuperClass.class.getDeclaredField("superPrivate");
        Field fSubPublic     = SubClass.class.getDeclaredField("subPublic");
        Field fSubPrivate    = SubClass.class.getDeclaredField("subPrivate");
        Field fInnerField    = InnerClass.class.getDeclaredField("innerField");

        // First call – builds the cache
        Collection<Field> firstCall = ReflectionUtils.getDeepDeclaredFields(InnerClass.class);
        // Second call – should hit the cache and return the same collection instance
        Collection<Field> secondCall = ReflectionUtils.getDeepDeclaredFields(InnerClass.class);

        // Verify caching (same reference)
        assertSame("Result should be cached and identical on subsequent calls", firstCall, secondCall);

        // Verify that the collection contains exactly the expected fields, no more, no less
        assertThat("Returned fields should match expected non‑static, non‑transient fields",
                firstCall,
                containsInAnyOrder(
                        fSuperPublic,
                        fSuperPrivate,
                        fSubPublic,
                        fSubPrivate,
                        fInnerField
                ));

        // Ensure that static, transient, and synthetic fields are NOT present
        for (Field field : firstCall) {
            assertFalse("Static fields must be excluded", java.lang.reflect.Modifier.isStatic(field.getModifiers()));
            assertFalse("Transient fields must be excluded", java.lang.reflect.Modifier.isTransient(field.getModifiers()));
            assertFalse("Synthetic fields must be excluded", field.isSynthetic());
        }
    }
}
