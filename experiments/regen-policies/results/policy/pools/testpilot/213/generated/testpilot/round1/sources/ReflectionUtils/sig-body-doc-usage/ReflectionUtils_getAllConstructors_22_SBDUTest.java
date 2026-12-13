package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_22_SBDUTest {

    // A test class with a variety of constructors to verify ordering.
    static class TestClass {
        public TestClass() { }
        public TestClass(int a) { }
        protected TestClass(String s, int i) { }
        TestClass(double d) { }               // package‑private
        private TestClass(Object o, String s, int i) { }
    }

    @Test
    public void testGetAllConstructors() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(TestClass.class);

        // Expect exactly five constructors.
        assertEquals("Unexpected number of constructors", 5, ctors.length);

        // Helper to describe a constructor for error messages.
        java.util.function.Function<Constructor<?>, String> desc = c ->
                String.format("%s %s(%d)", Modifier.toString(c.getModifiers()),
                        c.getName(),
                        c.getParameterCount());

        // 0: public constructor with most parameters (int)
        assertTrue("First constructor should be public", Modifier.isPublic(ctors[0].getModifiers()));
        assertEquals("First constructor parameter count", 1, ctors[0].getParameterCount());
        assertEquals("First constructor parameter type", int.class, ctors[0].getParameterTypes()[0]);

        // 1: public no‑arg constructor
        assertTrue("Second constructor should be public", Modifier.isPublic(ctors[1].getModifiers()));
        assertEquals("Second constructor parameter count", 0, ctors[1].getParameterCount());

        // 2: protected constructor (String, int)
        assertTrue("Third constructor should be protected", Modifier.isProtected(ctors[2].getModifiers()));
        assertEquals("Third constructor parameter count", 2, ctors[2].getParameterCount());
        assertArrayEquals("Third constructor parameter types",
                new Class<?>[]{String.class, int.class},
                ctors[2].getParameterTypes());

        // 3: package‑private constructor (double)
        assertTrue("Fourth constructor should be package‑private",
                !Modifier.isPublic(ctors[3].getModifiers())
                        && !Modifier.isProtected(ctors[3].getModifiers())
                        && !Modifier.isPrivate(ctors[3].getModifiers()));
        assertEquals("Fourth constructor parameter count", 1, ctors[3].getParameterCount());
        assertEquals("Fourth constructor parameter type", double.class, ctors[3].getParameterTypes()[0]);

        // 4: private constructor (Object, String, int)
        assertTrue("Fifth constructor should be private", Modifier.isPrivate(ctors[4].getModifiers()));
        assertEquals("Fifth constructor parameter count", 3, ctors[4].getParameterCount());
        assertArrayEquals("Fifth constructor parameter types",
                new Class<?>[]{Object.class, String.class, int.class},
                ctors[4].getParameterTypes());

        // Optional: verify the whole ordering matches the expected description list.
        String[] expected = {
                "public com.cedarsoftware.util.ReflectionUtils_getAllConstructors_22_SBDUTest$TestClass(1)",
                "public com.cedarsoftware.util.ReflectionUtils_getAllConstructors_22_SBDUTest$TestClass(0)",
                "protected com.cedarsoftware.util.ReflectionUtils_getAllConstructors_22_SBDUTest$TestClass(2)",
                " package com.cedarsoftware.util.ReflectionUtils_getAllConstructors_22_SBDUTest$TestClass(1)",
                "private com.cedarsoftware.util.ReflectionUtils_getAllConstructors_22_SBDUTest$TestClass(3)"
        };
        for (int i = 0; i < ctors.length; i++) {
            assertEquals("Constructor order mismatch at index " + i, expected[i], desc.apply(ctors[i]));
        }
    }
}
