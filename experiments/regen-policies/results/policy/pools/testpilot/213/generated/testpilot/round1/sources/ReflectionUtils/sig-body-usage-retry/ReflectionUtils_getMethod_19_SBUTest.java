package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_19_SBUTest {

    // Simple class hierarchy to exercise inheritance and over‑loading
    public static class Base {
        protected String greet(String name) {
            return "Hello " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }
    }

    public static class Derived extends Base {
        // overload of greet – different parameter list
        public String greet(String name, int times) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < times; i++) {
                sb.append(super.greet(name));
                if (i < times - 1) sb.append(' ');
            }
            return sb.toString();
        }
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve a method declared in the base class via the derived class
        Method baseGreet = ReflectionUtils.getMethod(Base.class, "greet", String.class);
        assertNotNull("Base.greet(String) should be found", baseGreet);
        assertEquals("Return type of Base.greet should be String", String.class, baseGreet.getReturnType());

        Method derivedInheritedGreet = ReflectionUtils.getMethod(Derived.class, "greet", String.class);
        assertNotNull("Derived should inherit Base.greet(String)", derivedInheritedGreet);
        // The Method objects represent the same underlying method; they may not be the same instance,
        // so we compare them with equals rather than identity.
        assertEquals("Method objects should be equal (same underlying method)", baseGreet, derivedInheritedGreet);

        // 2. Retrieve an overloaded method defined in the derived class
        Method derivedGreetOverload = ReflectionUtils.getMethod(Derived.class, "greet", String.class, int.class);
        assertNotNull("Derived.greet(String,int) should be found", derivedGreetOverload);
        assertEquals("Return type of Derived.greet overload should be String",
                String.class, derivedGreetOverload.getReturnType());

        // 3. Verify caching – a second call returns the exact same Method instance
        Method cachedDerivedGreetOverload = ReflectionUtils.getMethod(Derived.class, "greet", String.class, int.class);
        assertSame("Second lookup should return cached Method instance", derivedGreetOverload, cachedDerivedGreetOverload);
    }
}
