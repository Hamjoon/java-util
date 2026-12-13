package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getMethod_3_SDTest {

    // Simple class hierarchy to exercise getMethod
    public static class Base {
        public void foo() { }
    }

    public static class Sub extends Base {
        public void foo(String s) { }
        public void bar(int i) { }
    }

    @Test
    public void testGetMethod() {
        // 1. No‑arg method inherited from Base – null types should be treated as no‑arg
        Method mInheritedNoArg = ReflectionUtils.getMethod(Sub.class, "foo", (Class<?>[]) null);
        assertNotNull("Inherited no‑arg method should be found", mInheritedNoArg);
        assertThat(mInheritedNoArg.getName(), is("foo"));
        assertThat(mInheritedNoArg.getDeclaringClass(), is(Base.class));

        // 2. Same lookup with an explicit empty array – should return the same Method instance (cached)
        Method mInheritedNoArgAgain = ReflectionUtils.getMethod(Sub.class, "foo", new Class<?>[0]);
        assertSame("Cached method should be returned for identical lookup", mInheritedNoArg, mInheritedNoArgAgain);

        // 3. Overloaded method declared in Sub
        Method mSubOverload = ReflectionUtils.getMethod(Sub.class, "foo", new Class<?>[]{String.class});
        assertNotNull("Overloaded method should be found", mSubOverload);
        assertThat(mSubOverload.getName(), is("foo"));
        assertThat(mSubOverload.getDeclaringClass(), is(Sub.class));
        assertArrayEquals(new Class<?>[]{String.class}, mSubOverload.getParameterTypes());

        // 4. Method declared in Sub with a primitive argument
        Method mBar = ReflectionUtils.getMethod(Sub.class, "bar", new Class<?>[]{int.class});
        assertNotNull("Method with primitive argument should be found", mBar);
        assertThat(mBar.getName(), is("bar"));
        assertThat(mBar.getDeclaringClass(), is(Sub.class));
        assertArrayEquals(new Class<?>[]{int.class}, mBar.getParameterTypes());

        // 5. Non‑existent method should return null
        Method mMissing = ReflectionUtils.getMethod(Sub.class, "doesNotExist", null);
        assertNull("Non‑existent method should return null", mMissing);
    }
}
