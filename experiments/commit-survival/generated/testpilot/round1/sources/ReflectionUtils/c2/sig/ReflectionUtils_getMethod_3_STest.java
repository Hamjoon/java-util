package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_STest {

    // Simple hierarchy to exercise inheritance and overload resolution
    static class Base {
        protected void baseMethod(String s) { }
    }

    static class Derived extends Base {
        public void derivedMethod(int i, String s) { }
        public void overloaded(int i) { }
        public void overloaded(String s) { }
    }

    @Test
    public void testGetMethod() {
        // 1. Find an inherited protected method
        Method mInherited = ReflectionUtils.getMethod(Derived.class,
                "baseMethod",
                new Class<?>[]{String.class});
        assertNotNull("Inherited method should be found", mInherited);
        assertEquals("Method name should match", "baseMethod", mInherited.getName());
        assertEquals("Declaring class should be Base", Base.class, mInherited.getDeclaringClass());

        // 2. Find an overloaded method with a String parameter
        Method mOverloadedString = ReflectionUtils.getMethod(Derived.class,
                "overloaded",
                new Class<?>[]{String.class});
        assertNotNull("Overloaded method (String) should be found", mOverloadedString);
        assertEquals("Method name should match", "overloaded", mOverloadedString.getName());
        assertArrayEquals("Parameter types should match",
                new Class<?>[]{String.class},
                mOverloadedString.getParameterTypes());

        // 3. Find an overloaded method with an int parameter
        Method mOverloadedInt = ReflectionUtils.getMethod(Derived.class,
                "overloaded",
                new Class<?>[]{int.class});
        assertNotNull("Overloaded method (int) should be found", mOverloadedInt);
        assertEquals("Method name should match", "overloaded", mOverloadedInt.getName());
        assertArrayEquals("Parameter types should match",
                new Class<?>[]{int.class},
                mOverloadedInt.getParameterTypes());

        // 4. Verify that a non‑existent method returns null (or throws NoSuchMethodException depending on implementation)
        Method mMissing = ReflectionUtils.getMethod(Derived.class,
                "nonExistent",
                new Class<?>[]{});
        assertNull("Non‑existent method should return null", mMissing);
    }
}
