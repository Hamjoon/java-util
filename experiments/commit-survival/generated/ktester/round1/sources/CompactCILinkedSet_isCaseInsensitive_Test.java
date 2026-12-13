package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedSet_isCaseInsensitive_Test {

    private CompactCILinkedSet<String> setUnderTest;

    /**
     * Helper subclass that exposes the protected method as public.
     * Used only when a public wrapper is desired (not required for current tests
     * because they reside in the same package, but kept for illustration).
     */
    static class PublicCompactCILinkedSet<E> extends CompactCILinkedSet<E> {

        public boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of CompactCILinkedSet for each test
        setUnderTest = new CompactCILinkedSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        setUnderTest = null;
    }

    @Test
    void isCaseInsensitive_ShouldReturnTrue() {
        // WHEN: invoking the protected method (accessible because the test is in the same package)
        boolean result = setUnderTest.isCaseInsensitive();
        // THEN: the method must always return true
        assertTrue(result, "CompactCILinkedSet.isCaseInsensitive() should return true");
    }

    /**
     * Verify that adding elements does not change the return value.
     */
    @Test
    void isCaseInsensitive_AfterAddingElements_ShouldReturnTrue() {
        // GIVEN: a populated set
        List<String> elements = Arrays.asList("alpha", "beta", "gamma", "delta");
        elements.forEach(setUnderTest::add);
        // WHEN: calling the method
        boolean result = setUnderTest.isCaseInsensitive();
        // THEN: still true
        assertTrue(result, "isCaseInsensitive() must remain true after adding elements");
    }

    /**
     * Verify that removing elements does not change the return value.
     */
    @Test
    void isCaseInsensitive_AfterRemovingElements_ShouldReturnTrue() {
        // GIVEN: a set with several elements
        setUnderTest.addAll(Arrays.asList("one", "two", "three"));
        // WHEN: remove a subset
        setUnderTest.remove("two");
        // THEN: method still returns true
        assertTrue(setUnderTest.isCaseInsensitive(), "isCaseInsensitive() must remain true after removing elements");
    }

    /**
     * Verify that clearing the set does not affect the method.
     */
    @Test
    void isCaseInsensitive_AfterClearingSet_ShouldReturnTrue() {
        // GIVEN: a populated set
        setUnderTest.addAll(Arrays.asList("x", "y", "z"));
        // WHEN: clear it
        setUnderTest.clear();
        // THEN: method still returns true
        assertTrue(setUnderTest.isCaseInsensitive(), "isCaseInsensitive() must remain true after clearing the set");
    }

    /**
     * Two independent instances (different generic types) must both return true.
     */
    @Test
    void isCaseInsensitive_OnMultipleIndependentInstances_ShouldReturnTrue() {
        // Instance 1 – String generic
        CompactCILinkedSet<String> stringSet = new CompactCILinkedSet<>();
        // Instance 2 – Integer generic
        CompactCILinkedSet<Integer> intSet = new CompactCILinkedSet<>();
        // Both should report true regardless of type
        assertTrue(stringSet.isCaseInsensitive(), "String‑typed instance should return true");
        assertTrue(intSet.isCaseInsensitive(), "Integer‑typed instance should return true");
    }

    /**
     * Invoke the protected method via reflection to prove accessibility does not matter.
     */
    @Test
    void isCaseInsensitive_ViaReflection_ShouldReturnTrue() throws Exception {
        // Obtain the protected method object
        Method method = CompactCILinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        // bypass protection
        method.setAccessible(true);
        // Invoke on the test instance
        Object result = method.invoke(setUnderTest);
        // Verify the result
        assertTrue(result instanceof Boolean && (Boolean) result, "Reflection invocation of isCaseInsensitive() must return true");
    }

    /**
     * Ensure that serialization and subsequent deserialization preserve the method's behavior.
     */
    @Test
    void isCaseInsensitive_AfterSerializationDeserialization_ShouldReturnTrue() throws Exception {
        // Populate the set with some data
        setUnderTest.addAll(Arrays.asList("a", "b", "c"));
        // Serialize to a byte array
        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(setUnderTest);
            oos.flush();
            serialized = baos.toByteArray();
        }
        // Deserialize back to a new instance
        CompactCILinkedSet<String> deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
            ObjectInputStream ois = new ObjectInputStream(bais)) {
            @SuppressWarnings("unchecked")
            CompactCILinkedSet<String> tmp = (CompactCILinkedSet<String>) ois.readObject();
            deserialized = tmp;
        }
        // The deserialized instance must still return true
        assertTrue(deserialized.isCaseInsensitive(), "isCaseInsensitive() must remain true after serialization round‑trip");
    }
}
