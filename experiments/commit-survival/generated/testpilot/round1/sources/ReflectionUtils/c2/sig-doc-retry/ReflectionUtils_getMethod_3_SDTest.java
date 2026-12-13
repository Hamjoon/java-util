package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_SDTest {

    // Simple class hierarchy used for the test
    public static class Base {
        public String greet() { return "hi"; }
        public void setValue(int v) {}
    }

    public static class Derived extends Base {
        public void derivedMethod(String s) {}
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve a no‑arg public method declared in the class
        Method mGreetBase = ReflectionUtils.getMethod(Base.class, "greet", null);
        assertNotNull("Method greet should be found on Base", mGreetBase);
        assertEquals("Method name should be greet", "greet", mGreetBase.getName());
        assertEquals("Declaring class should be Base", Base.class, mGreetBase.getDeclaringClass());

        // 2. Retrieve the same method via an inheriting subclass – should return an equivalent Method object
        Method mGreetDerived = ReflectionUtils.getMethod(Derived.class, "greet", null);
        assertNotNull("Inherited method greet should be found on Derived", mGreetDerived);
        // The Method objects may not be the same instance, but they must be equal (same signature)
        assertEquals("Method retrieved from subclass should be equal to the one from the superclass",
                     mGreetBase, mGreetDerived);

        // 3. Retrieve a method with a single parameter declared in the subclass
        Method mDerived = ReflectionUtils.getMethod(Derived.class, "derivedMethod", new Class[]{String.class});
        assertNotNull("Method derivedMethod should be found on Derived", mDerived);
        assertEquals("Method name should be derivedMethod", "derivedMethod", mDerived.getName());
        assertEquals("Declaring class should be Derived", Derived.class, mDerived.getDeclaringClass());

        // 4. Retrieve a method with a primitive parameter declared in the superclass via the subclass
        Method mSetValue = ReflectionUtils.getMethod(Derived.class, "setValue", new Class[]{int.class});
        assertNotNull("Inherited method setValue should be found on Derived", mSetValue);
        assertEquals("Method name should be setValue", "setValue", mSetValue.getName());
        assertEquals("Declaring class should be Base", Base.class, mSetValue.getDeclaringClass());

        // 5. Verify that passing an empty array is treated the same as null for a no‑arg method
        Method mGreetEmpty = ReflectionUtils.getMethod(Base.class, "greet", new Class[0]);
        // Again, equality (signature) is sufficient – the actual Method instance may differ
        assertEquals("Empty type array should yield an equal Method as null", mGreetBase, mGreetEmpty);
    }
}
