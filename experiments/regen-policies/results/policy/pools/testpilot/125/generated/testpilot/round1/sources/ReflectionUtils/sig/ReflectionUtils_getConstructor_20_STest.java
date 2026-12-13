package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_STest {

    // Simple class with several constructors to exercise ReflectionUtils#getConstructor
    private static class Sample {
        String value;
        int number;

        Sample() {
            // no‑arg constructor
        }

        Sample(String value) {
            this.value = value;
        }

        Sample(int number, String value) {
            this.number = number;
            this.value = value;
        }
    }

    @Test
    public void testGetConstructor() throws Exception {
        // 1️⃣ Retrieve the (String) constructor and verify its signature
        Constructor<?> stringCtor = ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{String.class});
        assertNotNull("Constructor with a single String parameter should be found", stringCtor);
        assertEquals("Constructor should have exactly one parameter", 1, stringCtor.getParameterTypes().length);
        assertEquals("Parameter type should be String", String.class, stringCtor.getParameterTypes()[0]);

        // 2️⃣ Use the obtained constructor to create an instance and verify state
        Sample stringInstance = (Sample) stringCtor.newInstance("hello");
        assertNotNull("Instance created via String constructor must not be null", stringInstance);
        assertEquals("Field 'value' should be initialized by the constructor", "hello", stringInstance.value);
        assertEquals("Field 'number' should remain default (0)", 0, stringInstance.number);

        // 3️⃣ Retrieve the no‑arg constructor (parameterTypes omitted) and verify it
        Constructor<?> noArgCtor = ReflectionUtils.getConstructor(Sample.class);
        assertNotNull("No‑arg constructor should be found", noArgCtor);
        assertEquals("No‑arg constructor should have zero parameters", 0, noArgCtor.getParameterTypes().length);

        // 4️⃣ Instantiate via the no‑arg constructor and verify default state
        Sample noArgInstance = (Sample) noArgCtor.newInstance();
        assertNotNull("Instance created via no‑arg constructor must not be null", noArgInstance);
        assertNull("Field 'value' should be null for no‑arg construction", noArgInstance.value);
        assertEquals("Field 'number' should be default (0) for no‑arg construction", 0, noArgInstance.number);
    }
}
