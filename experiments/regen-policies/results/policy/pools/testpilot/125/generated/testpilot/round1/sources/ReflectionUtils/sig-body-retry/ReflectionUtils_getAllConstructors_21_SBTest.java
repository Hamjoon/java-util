package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_21_SBTest {

    /**
     * Helper class used for the constructor tests.
     * Declared as a static nested class so that it does **not** receive an implicit
     * reference to the enclosing test instance (which would add a synthetic
     * parameter to every constructor and break the signature checks).
     */
    static class TestClass {
        public TestClass() {}
        protected TestClass(String s) {}
        private TestClass(int i) {}
    }

    @Test
    public void testGetAllConstructors() {
        // 1. Null argument should yield an empty array
        Constructor<?>[] nullResult = ReflectionUtils.getAllConstructors(null);
        assertNotNull(nullResult);
        assertEquals(0, nullResult.length);

        // 2. First invocation – obtain constructors
        Constructor<?>[] first = ReflectionUtils.getAllConstructors(TestClass.class);
        assertNotNull(first);
        assertEquals(3, first.length);

        // 3. Second invocation – should return the *same* Constructor objects (cache test)
        Constructor<?>[] second = ReflectionUtils.getAllConstructors(TestClass.class);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertSame("Constructor instances should be cached and identical", first[i], second[i]);
        }

        // 4. Verify that non‑public constructors have been made accessible
        for (Constructor<?> ctor : first) {
            if (!Modifier.isPublic(ctor.getModifiers())) {
                // isAccessible() is deprecated but still functional for the test purpose
                assertTrue("Non‑public constructor should be accessible after caching", ctor.isAccessible());
            }
        }

        // 5. Verify that we indeed have the three expected signatures
        boolean hasNoArg = false, hasString = false, hasInt = false;
        for (Constructor<?> ctor : first) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 0) {
                hasNoArg = true;
            } else if (params.length == 1 && params[0] == String.class) {
                hasString = true;
            } else if (params.length == 1 && params[0] == int.class) {
                hasInt = true;
            }
        }
        assertTrue("Should contain public no‑arg constructor", hasNoArg);
        assertTrue("Should contain protected String‑arg constructor", hasString);
        assertTrue("Should contain private int‑arg constructor", hasInt);
    }
}
