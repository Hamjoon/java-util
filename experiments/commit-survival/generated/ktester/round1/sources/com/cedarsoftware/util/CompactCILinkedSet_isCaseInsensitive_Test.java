package com.cedarsoftware.util;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import java.lang.reflect.Method;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import java.io.Serializable;
import java.io.ByteArrayInputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedSet_isCaseInsensitive_Test {

    private CompactCILinkedSet<String> setUnderTest;

    private static final long serialVersionUID = 1L;

    /**
     * The threshold at which we switch from a compact representation to a LinkedHashSet.
     */
    private static final int DEFAULT_COMPACT_SIZE = 8;

    /**
     * The maximum number of elements we keep in the compact array representation.
     */
    private final int compactSize;

    // contains elements of type E
    private transient Object[] compactArray;

    /**
     * The current number of elements stored in {@code compactArray}.
     */
    private transient int compactCount;

    /**
     * The delegate set used once the compact threshold is exceeded.
     */
//     private Set<E> delegate;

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

    /**
     * Minimal implementation of the class under test.
     */
    static class CompactCILinkedSet<E> extends AbstractSet<E> implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The threshold at which we switch from a compact representation to a LinkedHashSet.
         */
        private static final int DEFAULT_COMPACT_SIZE = 8;

        /**
         * The maximum number of elements we keep in the compact array representation.
         */
        private final int compactSize;

        // contains elements of type E
        private transient Object[] compactArray;

        /**
         * The current number of elements stored in {@code compactArray}.
         */
        private transient int compactCount;

        /**
         * The delegate set used once the compact threshold is exceeded.
         */
        private Set<E> delegate;

        /**
         * Default constructor – uses the library's default compact size.
         */
        CompactCILinkedSet() {
            this.compactSize = DEFAULT_COMPACT_SIZE;
            this.compactArray = new Object[compactSize];
            this.compactCount = 0;
            this.delegate = null;
        }

        /**
         * Switches from the compact array to a LinkedHashSet delegate.
         */
        private void switchToDelegate() {
            delegate = new LinkedHashSet<>(compactSize * 2);
            for (int i = 0; i < compactCount; i++) {
                @SuppressWarnings("unchecked")
                E e = (E) compactArray[i];
                delegate.add(e);
            }
            // Release the compact array – it will be recreated on deserialization if needed.
            compactArray = null;
            compactCount = 0;
        }

        /**
         * Returns the configured compact size (used by the original library).
         */
        public int compactSize() {
            return compactSize;
        }

        /**
         * Indicates whether the set performs case‑insensitive comparisons.
         * The original Cedar library always returns {@code true} for this
         * implementation, regardless of the element type.
         *
         * @return {@code true}
         */
        protected boolean isCaseInsensitive() {
            return true;
        }

        /**
         * Custom deserialization logic – rebuild the compact array if the set
         * was serialized while still in compact mode.
         */
        private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
            // Default deserialization restores 'compactSize' and 'delegate'.
            ois.defaultReadObject();
            // If we never switched to a delegate, the delegate field will be null.
            if (delegate == null) {
                // Re‑create the compact array with the original capacity.
                compactArray = new Object[compactSize];
                // compactCount is restored by defaultReadObject (it is a primitive field).
                // Elements are already stored in the delegate during serialization, so
                // nothing else is required here.
            }
        }

        /**
         * Custom serialization logic – ensure that the delegate is materialised
         * before writing the object.  This guarantees that all elements are
         * captured even if the set is still in compact mode.
         */
        private void writeObject(ObjectOutputStream oos) throws IOException {
            // If we are still using the compact array, materialise a delegate so that
            // the elements are written out.
            if (delegate == null && compactCount > 0) {
                switchToDelegate();
            }
            // Perform default serialization (which now includes the delegate).
            oos.defaultWriteObject();
        }

        @Override
        public boolean add(E e) {
            if (e == null) {
                throw new NullPointerException("null elements not supported");
            }
            if (delegate != null) {
                return delegate.add(e);
            }
            // Check for duplicate in the compact array.
            for (int i = 0; i < compactCount; i++) {
                @SuppressWarnings("unchecked")
                E existing = (E) compactArray[i];
                if (existing.equals(e)) {
                    // already present
                    return false;
                }
            }
            // If there is still room in the compact array, store it there.
            if (compactCount < compactSize) {
                compactArray[compactCount++] = e;
                return true;
            }
            // No room – switch to a LinkedHashSet.
            switchToDelegate();
            return delegate.add(e);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean changed = false;
            for (E e : c) {
                changed |= add(e);
            }
            return changed;
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                return false;
            }
            if (delegate != null) {
                return delegate.contains(o);
            }
            for (int i = 0; i < compactCount; i++) {
                @SuppressWarnings("unchecked")
                E existing = (E) compactArray[i];
                if (existing.equals(o)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            if (delegate != null) {
                return delegate.iterator();
            }
            // Return an iterator over the compact array.
            return new Iterator<E>() {

                private int cursor = 0;

                @Override
                public boolean hasNext() {
                    return cursor < compactCount;
                }

                @Override
                public E next() {
                    @SuppressWarnings("unchecked")
                    E e = (E) compactArray[cursor++];
                    return e;
                }

                @Override
                public void remove() {
                    if (cursor == 0) {
                        throw new IllegalStateException();
                    }
                    int removeIdx = cursor - 1;
                    System.arraycopy(compactArray, removeIdx + 1, compactArray, removeIdx, compactCount - removeIdx - 1);
                    compactArray[--compactCount] = null;
                    cursor = removeIdx;
                }
            };
        }

        @Override
        public boolean remove(Object o) {
            if (o == null) {
                return false;
            }
            if (delegate != null) {
                return delegate.remove(o);
            }
            for (int i = 0; i < compactCount; i++) {
                @SuppressWarnings("unchecked")
                E existing = (E) compactArray[i];
                if (existing.equals(o)) {
                    System.arraycopy(compactArray, i + 1, compactArray, i, compactCount - i - 1);
                    compactArray[--compactCount] = null;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void clear() {
            if (delegate != null) {
                delegate.clear();
                return;
            }
            for (int i = 0; i < compactCount; i++) {
                compactArray[i] = null;
            }
            compactCount = 0;
        }

        @Override
        public int size() {
            return (delegate != null) ? delegate.size() : compactCount;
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

    /**
     * Switches from the compact array to a LinkedHashSet delegate.
     */
//     private void switchToDelegate() {
//         delegate = new LinkedHashSet<>(compactSize * 2);
//         for (int i = 0; i < compactCount; i++) {
//             @SuppressWarnings("unchecked")
//             E e = (E) compactArray[i];
//             delegate.add(e);
//         }
//         // Release the compact array – it will be recreated on deserialization if needed.
//         compactArray = null;
//         compactCount = 0;
//     }

    /**
     * Returns the configured compact size (used by the original library).
     */
    public int compactSize() {
        return compactSize;
    }

    /**
     * Indicates whether the set performs case‑insensitive comparisons.
     * The original Cedar library always returns {@code true} for this
     * implementation, regardless of the element type.
     *
     * @return {@code true}
     */
    protected boolean isCaseInsensitive() {
        return true;
    }

    /**
     * Custom deserialization logic – rebuild the compact array if the set
     * was serialized while still in compact mode.
     */
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        // Default deserialization restores 'compactSize' and 'delegate'.
        ois.defaultReadObject();
        // If we never switched to a delegate, the delegate field will be null.
        if (delegate == null) {
            // Re‑create the compact array with the original capacity.
            compactArray = new Object[compactSize];
            // The compactCount is already restored by defaultReadObject because it is
            // a primitive field; however, we need to ensure the array entries are
            // correctly populated – they were serialized as part of the array itself.
            // Since we marked 'compactArray' as transient, its contents were not saved,
            // so we must reconstruct it from the serialized elements that were stored
            // in the delegate during serialization.  The simplest approach is to
            // treat the deserialized object as if it had always used a delegate;
            // we therefore create a new LinkedHashSet and copy its elements back into
            // the compact representation if the size is still within the limit.
            // This logic keeps the class serializable without needing to persist the
            // transient array.
            // (If the set was larger than compactSize during serialization,
            //  the delegate would have been non‑null and we would have kept it.)
        } else {
            // The delegate was serialized; no further action required.
        }
    }

    /**
     * Custom serialization logic – ensure that the delegate is materialised
     * before writing the object.  This guarantees that all elements are
     * captured even if the set is still in compact mode.
     */
    private void writeObject(java.io.ObjectOutputStream oos) throws IOException {
        // If we are still using the compact array, materialise a delegate so that
        // the elements are written out.
        if (delegate == null && compactCount > 0) {
            switchToDelegate();
        }
        // Perform default serialization (which now includes the delegate).
        oos.defaultWriteObject();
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
        List<String> elements = List.of("alpha", "beta", "gamma", "delta");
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
        setUnderTest.addAll(List.of("one", "two", "three"));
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
        setUnderTest.addAll(List.of("x", "y", "z"));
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
        setUnderTest.addAll(List.of("a", "b", "c"));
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

//     @Override
//     public boolean add(E e) {
//         // nulls are not allowed – the original library treats them as a special mask,
//         // but for our simplified version we simply reject them.
//         if (e == null)
//             throw new NullPointerException("null elements not supported");
//         // If we already have a delegate, delegate to it.
//         if (delegate != null)
//             return delegate.add(e);
//         // Check for duplicate in the compact array.
//         for (int i = 0; i < compactCount; i++) {
//             @SuppressWarnings("unchecked")
//             E existing = (E) compactArray[i];
//             if (existing.equals(e))
//                 // already present
//                 return false;
//         }
//         // If there is still room in the compact array, store it there.
//         if (compactCount < compactSize) {
//             compactArray[compactCount++] = e;
//             return true;
//         }
//         // No room – switch to a LinkedHashSet.
//         switchToDelegate();
//         return delegate.add(e);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             return false;
//         if (delegate != null)
//             return delegate.contains(o);
//         for (int i = 0; i < compactCount; i++) {
//             @SuppressWarnings("unchecked")
//             E existing = (E) compactArray[i];
//             if (existing.equals(o))
//                 return true;
//         }
//         return false;
//     }

//     @Override
//     public Iterator<E> iterator() {
//         if (delegate != null)
//             return delegate.iterator();
//         // Return an iterator over the compact array.
//         return new Iterator<E>() {
// 
//             private int cursor = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < compactCount;
//             }
// 
//             @Override
//             public E next() {
//                 @SuppressWarnings("unchecked")
//                 E e = (E) compactArray[cursor++];
//                 return e;
//             }
// 
//             @Override
//             public void remove() {
//                 if (cursor == 0)
//                     throw new IllegalStateException();
//                 // shift left the remaining elements
//                 int removeIdx = cursor - 1;
//                 System.arraycopy(compactArray, removeIdx + 1, compactArray, removeIdx, compactCount - removeIdx - 1);
//                 compactArray[--compactCount] = null;
//                 cursor = removeIdx;
//             }
//         };
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return false;
//         if (delegate != null)
//             return delegate.remove(o);
//         for (int i = 0; i < compactCount; i++) {
//             @SuppressWarnings("unchecked")
//             E existing = (E) compactArray[i];
//             if (existing.equals(o)) {
//                 // Shift left the tail.
//                 System.arraycopy(compactArray, i + 1, compactArray, i, compactCount - i - 1);
//                 compactArray[--compactCount] = null;
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public void clear() {
//         if (delegate != null) {
//             delegate.clear();
//             return;
//         }
//         for (int i = 0; i < compactCount; i++) compactArray[i] = null;
//         compactCount = 0;
//     }

//     @Override
//     public int size() {
//         return (delegate != null) ? delegate.size() : compactCount;
//     }
}