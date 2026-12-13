package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ReflectionUtils#getConstructor(Class, Class[])}.
 */
public class ReflectionUtils_getConstructor_21_STest {

    /** Simple class with several constructors to exercise the utility method. */
    public static class Sample {
        private final String s;
        private final Integer i;

        public Sample() {
            this.s = null;
            this.i = null;
        }

        public Sample(String s) {
            this.s = s;
            this.i = null;
        }

        private Sample(Integer i) {
            this.s = null;
            this.i = i;
        }

        public String getS() {
            return s;
        }

        public Integer getI() {
            return i;
        }
    }

    @Test
    public void testGetConstructor() throws Exception {
        // 1️⃣  Public constructor with a String argument
        Constructor<?> stringCtor = ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{String.class});
        assertNotNull("Public String constructor should be found", stringCtor);
        assertArrayEquals(new Class<?>[]{String.class}, stringCtor.getParameterTypes());

        // Verify we can instantiate via the returned constructor
        Object stringInstance = stringCtor.newInstance("hello");
        assertTrue("Instance should be of type Sample", stringInstance instanceof Sample);
        assertEquals("hello", ((Sample) stringInstance).getS());

        // 2️⃣  Private constructor with an Integer argument – the utility should still locate it
        Constructor<?> integerCtor = ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{Integer.class});
        assertNotNull("Private Integer constructor should be found", integerCtor);
        assertArrayEquals(new Class<?>[]{Integer.class}, integerCtor.getParameterTypes());

        // The returned constructor should be accessible (ReflectionUtils typically makes it accessible)
        // Attempt to instantiate to confirm accessibility
        Object integerInstance = integerCtor.newInstance(42);
        assertTrue("Instance should be of type Sample", integerInstance instanceof Sample);
        assertEquals(Integer.valueOf(42), ((Sample) integerInstance).getI());

        // 3️⃣  No‑argument constructor – ensure it is also located correctly
        Constructor<?> noArgCtor = ReflectionUtils.getConstructor(Sample.class, new Class<?>[0]);
        assertNotNull("No‑arg constructor should be found", noArgCtor);
        assertEquals(0, noArgCtor.getParameterTypes().length);
        Object noArgInstance = noArgCtor.newInstance();
        assertTrue("Instance should be of type Sample", noArgInstance instanceof Sample);
    }
}
