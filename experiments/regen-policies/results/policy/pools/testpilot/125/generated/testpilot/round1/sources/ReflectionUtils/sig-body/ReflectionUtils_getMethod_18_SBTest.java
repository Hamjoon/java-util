package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_18_SBTest {

    // Simple inheritance hierarchy to exercise different visibility levels
    static class SuperClass {
        private void secret() { /* no‑op */ }

        public String greet(String name) {
            return "Hello " + name;
        }
    }

    static class SubClass extends SuperClass {
        protected int add(int a, int b) {
            return a + b;
        }
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1️⃣ Retrieve a private method declared in a superclass.
        Method secretMethod1 = ReflectionUtils.getMethod(SubClass.class, "secret", new Class<?>[0]);
        assertNotNull("private method 'secret' should be found", secretMethod1);

        // Verify caching – the same Method instance should be returned on a second call.
        Method secretMethod2 = ReflectionUtils.getMethod(SubClass.class, "secret", new Class<?>[0]);
        assertSame("Method instances should be cached and identical", secretMethod1, secretMethod2);

        // Invoke the private method (make it accessible first).
        secretMethod1.setAccessible(true);
        Object secretResult = secretMethod1.invoke(new SubClass());
        assertNull("void method should return null via reflection", secretResult);

        // 2️⃣ Retrieve a protected method declared in the subclass.
        Method addMethod = ReflectionUtils.getMethod(SubClass.class, "add", new Class[]{int.class, int.class});
        assertNotNull("protected method 'add' should be found", addMethod);
        Object addResult = addMethod.invoke(new SubClass(), 2, 3);
        assertEquals("add(2,3) should return 5", 5, ((Integer) addResult).intValue());

        // 3️⃣ Retrieve a public method inherited from the superclass.
        Method greetMethod = ReflectionUtils.getMethod(SubClass.class, "greet", new Class[]{String.class});
        assertNotNull("public method 'greet' should be found", greetMethod);
        Object greetResult = greetMethod.invoke(new SubClass(), "World");
        assertEquals("greet('World') should return 'Hello World'", "Hello World", greetResult);
    }
}
