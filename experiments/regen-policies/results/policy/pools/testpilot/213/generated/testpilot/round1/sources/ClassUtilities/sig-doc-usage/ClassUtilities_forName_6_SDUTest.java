package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_6_SDUTest {

    @Test
    public void testForName() {
        // Use the current thread's context class loader – the same loader that loaded this test.
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // 1. Normal class – should be found.
        Class<?> arrayList = ClassUtilities.forName("java.util.ArrayList", loader);
        assertEquals(java.util.ArrayList.class, arrayList);

        // 2. Primitive type – the method supports the JVM internal name for primitives.
        Class<?> intPrimitive = ClassUtilities.forName("int", loader);
        assertEquals(int.class, intPrimitive);

        // 3. Array type – using the JVM internal name for an int array.
        Class<?> intArray = ClassUtilities.forName("[I", loader);
        assertEquals(int[].class, intArray);

        // 4. Inner class – using the '$' separator.
        Class<?> mapEntry = ClassUtilities.forName("java.util.Map$Entry", loader);
        assertEquals(java.util.Map.Entry.class, mapEntry);

        // 5. Non‑existent class – should return null rather than throwing.
        Class<?> missing = ClassUtilities.forName("com.cedarsoftware.util.NonExistentClass", loader);
        assertNull(missing);
    }
}
