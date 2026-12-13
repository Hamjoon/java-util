package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SDUTest {

    // Sample class with constructors of various visibility and signatures
    static class Sample {
        private Sample() {}
        private Sample(String s, int i) {}
        public Sample(double d) {}
    }

    @Test
    public void testGetConstructor() throws Exception {
        // 1. Retrieve the private constructor (String, int)
        Constructor<?> ctor = ReflectionUtils.getConstructor(Sample.class, String.class, int.class);
        assertNotNull("Constructor should be found", ctor);
        assertArrayEquals("Parameter types must match",
                new Class[]{String.class, int.class},
                ctor.getParameterTypes());

        // Verify that we can make it accessible and instantiate the object
        ctor.setAccessible(true);
        Object instance = ctor.newInstance("hello", 42);
        assertTrue("Instance should be of type Sample", instance instanceof Sample);

        // 2. Attempt to retrieve a non‑existent constructor (long)
        Constructor<?> missing = ReflectionUtils.getConstructor(Sample.class, long.class);
        assertNull("Non‑existent constructor should return null", missing);
    }
}
