package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Method;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CompactLinkedSet_getNewSet_Test {

    /**
     * Concrete subclass that makes the protected {@code getNewSet()} method visible.
     *
     * @param <E> the element type
     */
    private static class ExposedCompactLinkedSet<E> extends CompactLinkedSet<E> implements // <-- make the subclass serializable for the test
    Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Calls the protected {@code getNewSet()} of {@link CompactLinkedSet}.
         *
         * @return the Set returned by the super implementation (expected to be {@code null})
         */
        public Set<E> callGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    void getNewSet_ShouldReturnNull() {
        // GIVEN a fresh CompactLinkedSet instance wrapped by the exposing subclass
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        // WHEN the protected getNewSet() method is invoked
        Set<String> result = set.callGetNewSet();
        // THEN the result must be null as per the current implementation
        assertNull(result, "CompactLinkedSet#getNewSet() should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewSet_ShouldReturnNull_OnFreshInstance() {
        // GIVEN a fresh CompactLinkedSet instance wrapped by the exposing subclass
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        // WHEN the protected getNewSet() method is invoked
        Set<String> result = set.callGetNewSet();
        // THEN the result must be null as per the current implementation
        assertNull(result, "CompactLinkedSet#getNewSet() should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewSet_ShouldReturnNull_AfterAddRemove() {
        ExposedCompactLinkedSet<Integer> set = new ExposedCompactLinkedSet<>();
        // Perform typical Set operations
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.remove(1));
        // The method must still return null
        assertNull(set.callGetNewSet(), "CompactLinkedSet#getNewSet() must remain null after add/remove operations");
    }

    @Test
    void getNewSet_ShouldReturnNull_AfterClear() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        // empty the set
        set.clear();
        assertNull(set.callGetNewSet(), "CompactLinkedSet#getNewSet() must remain null after clear()");
    }

    @Test
    void getNewSet_ShouldReturnNull_AfterBulkOperations() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        // Populate with a large collection
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add("elem-" + i);
        }
        set.addAll(many);
        assertEquals(100, set.size());
        // Remove a subset
        set.removeAll(many.subList(0, 50));
        assertEquals(50, set.size());
        // Retain only a small subset
        set.retainAll(Arrays.asList("elem-75", "elem-99"));
        assertEquals(2, set.size());
        // Still must return null
        assertNull(set.callGetNewSet(), "CompactLinkedSet#getNewSet() must remain null after bulk operations");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewSet_ShouldReturnNull_ViaReflection() throws Exception {
        CompactLinkedSet<String> raw = new CompactLinkedSet<>();
        // Obtain the protected method via reflection
        Method method = CompactLinkedSet.class.getDeclaredMethod("getNewSet");
        method.setAccessible(true);
        // Invoke on the raw instance
        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(raw);
        assertNull(result, "Reflectively invoked getNewSet() should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewSet_ShouldReturnNull_ViaSuperclassReference() {
        // Variable typed as the superclass
        CompactSet<String> superRef = new ExposedCompactLinkedSet<>();
        // Cast back to the exposing subclass to call the public wrapper
        ExposedCompactLinkedSet<String> exposed = (ExposedCompactLinkedSet<String>) superRef;
        assertNull(exposed.callGetNewSet(), "getNewSet() must return null when the instance is referenced via its superclass");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewSet_ShouldReturnNull_AfterSerialization() throws IOException, ClassNotFoundException {
        ExposedCompactLinkedSet<String> original = new ExposedCompactLinkedSet<>();
        original.addAll(Arrays.asList("x", "y", "z"));
        // Serialize to a byte array
        byte[] bytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            bytes = bos.toByteArray();
        }
        // Deserialize back
        ExposedCompactLinkedSet<String> deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            @SuppressWarnings("unchecked")
            ExposedCompactLinkedSet<String> tmp = (ExposedCompactLinkedSet<String>) in.readObject();
            deserialized = tmp;
        }
        // The method must still return null
        assertNull(deserialized.callGetNewSet(), "CompactLinkedSet#getNewSet() should remain null after serialization/deserialization");
    }
}
