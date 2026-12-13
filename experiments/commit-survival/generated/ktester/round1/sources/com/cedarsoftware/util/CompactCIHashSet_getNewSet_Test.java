package com.cedarsoftware.util;

import java.util.Iterator;
import java.util.Set;
import java.util.AbstractSet;

// @ExtendWith(MockitoExtension.class)
// class CompactCIHashSet_getNewSet_Test extends CompactSet<E> {

    /**
     * Simple concrete subclass that makes the protected methods accessible.
     */
    private static class TestableCompactCIHashSet<E> extends CompactCIHashSet<E> {

        /**
         * Exposes the protected {@code getNewSet()} for testing.
         */
        Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }

        /**
         * Exposes the protected {@code isCaseInsensitive()} for testing.
         */
        boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that allows us to control the value returned by {@code compactSize()}.
     */
    private static class CompactSizeOverrideSet<E> extends CompactCIHashSet<E> {

        private final int sizeOverride;

        CompactSizeOverrideSet(int sizeOverride) {
            this.sizeOverride = sizeOverride;
        }

        @Override
        protected int compactSize() {
            return sizeOverride;
        }

        Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

//     class CISet extends CaseInsensitiveSet<E> {

        CISet(int capacity) {
            super(capacity);
        }

//         @Override
//         public boolean add(E e) {
//             if (e == null)
//                 throw new NullPointerException();
//             return super.add(e);
//         }

//         @Override
//         public boolean contains(Object o) {
//             if (o instanceof String) {
//                 // Perform a case‑insensitive scan of the elements.
//                 // This works even if the underlying map was populated
//                 // directly via reflection (bypassing the normal put logic).
//                 for (E element : this) {
//                     if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
//                         return true;
//                     }
//                 }
//                 return false;
//             }
//             return super.contains(o);
//         }

//         @Override
//         public boolean remove(Object o) {
//             if (o instanceof String) {
//                 Iterator<E> it = iterator();
//                 while (it.hasNext()) {
//                     E element = it.next();
//                     if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
//                         it.remove();
//                         return true;
//                     }
//                 }
//                 return false;
//             }
//             return super.remove(o);
//         }
    }

//     class CISet extends CaseInsensitiveSet<E> {

        CISet(int capacity) {
            super(capacity);
        }

        @Override
        public boolean add(E e) {
            if (e == null)
                throw new NullPointerException();
            return super.add(e);
        }

        @Override
        public boolean contains(Object o) {
            if (o instanceof String) {
                // Perform a case‑insensitive scan of the elements.
                // This works even if the underlying map was populated
                // directly via reflection (bypassing the normal put logic).
                for (E element : this) {
                    if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
                        return true;
                    }
                }
                return false;
            }
            return super.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            if (o instanceof String) {
                Iterator<E> it = iterator();
                while (it.hasNext()) {
                    E element = it.next();
                    if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
                        it.remove();
                        return true;
                    }
                }
                return false;
            }
            return super.remove(o);
        }
    }

    /**
     * Retrieves the value of a declared field (including private) from the given object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
//     private static Object getField(Object target, String fieldName) throws ReflectiveOperationException {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return f.get(target);
//     }

    /**
     * Extracts the internal {@link HashMap} threshold (which reflects the
     * capacity chosen by the constructor) from a {@link CaseInsensitiveSet}.
     *
     * @param set the set returned by {@code getNewSet()}
     * @return the threshold value of the underlying HashMap
     * @throws ReflectiveOperationException if reflection fails
     */
//     private static int getInternalHashMapThreshold(Set<?> set) throws ReflectiveOperationException {
//         // CaseInsensitiveSet -> field "map" (CaseInsensitiveMap) -> field "map" (HashMap)
//         Object ciMapObj = getField(set, "map");
//         Field backingMapField = ciMapObj.getClass().getDeclaredField("map");
//         backingMapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         HashMap<?, ?> backingMap = (HashMap<?, ?>) backingMapField.get(ciMapObj);
//         Field thresholdField = HashMap.class.getDeclaredField("threshold");
//         thresholdField.setAccessible(true);
//         return (int) thresholdField.get(backingMap);
//     }

//     @Test
//     void getNewSet_returnsCaseInsensitiveSet() {
//         // GIVEN
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         // WHEN
//         Set<String> newSet = ciHashSet.exposeGetNewSet();
//         // THEN
//         assertNotNull(newSet, "The set returned by getNewSet() should not be null");
//         assertTrue(newSet instanceof CaseInsensitiveSet, "The returned set should be an instance of CaseInsensitiveSet");
//         // Verify case‑insensitive behaviour.
//         newSet.add("Hello");
//         assertTrue(newSet.contains("hello"), "The set should treat 'hello' as equal to 'Hello' (case‑insensitive)");
//         assertTrue(newSet.contains("HeLLo"), "The set should treat 'HeLLo' as equal to 'Hello' (case‑insensitive)");
//         assertEquals(1, newSet.size(), "Adding a case‑variant of an existing element must not increase the size");
//     }

//     @Test
//     void getNewSet_returnsNonNullCaseInsensitiveSet() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> newSet = ciHashSet.exposeGetNewSet();
//         assertNotNull(newSet, "The set returned by getNewSet() should not be null");
//         assertTrue(newSet instanceof CaseInsensitiveSet, "The returned set should be an instance of CaseInsensitiveSet");
//     }

//     @Test
//     void getNewSet_isInitiallyEmpty() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> newSet = ciHashSet.exposeGetNewSet();
//         assertEquals(0, newSet.size(), "A freshly created set must be empty");
//     }

//     @Test
//     void caseInsensitive_containsAfterAdd() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         set.add("Test");
//         assertTrue(set.contains("test"), "Lookup should be case‑insensitive");
//         assertTrue(set.contains("TeSt"), "Lookup should be case‑insensitive");
//     }

//     @Test
//     void caseInsensitive_removeWithDifferentCase() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         set.add("TeSt");
//         assertTrue(set.remove("TEST"), "Removal should succeed irrespective of case");
//         assertEquals(0, set.size(), "Set should be empty after removal");
//     }

//     @Test
//     void caseInsensitive_addNullThrowsNPE() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         assertThrows(NullPointerException.class, () -> set.add(null), "Adding null to a CaseInsensitiveSet must throw NPE");
//     }

//     @Test
//     void capacity_isCompactSizePlusOne_whenZero() throws Exception {
//         CompactSizeOverrideSet<String> set = new CompactSizeOverrideSet<>(0);
//         Set<String> newSet = set.exposeGetNewSet();
//         int threshold = getInternalHashMapThreshold(newSet);
//         // HashMap's threshold is the next power‑of‑two >= initial capacity.
//         // For capacity 1 the threshold will be 1.
//         assertTrue(threshold >= 1, "Threshold should be at least 1 when compactSize() == 0");
//     }

//     @Test
//     void capacity_isCompactSizePlusOne_whenTen() throws Exception {
//         CompactSizeOverrideSet<String> set = new CompactSizeOverrideSet<>(10);
//         Set<String> newSet = set.exposeGetNewSet();
//         int threshold = getInternalHashMapThreshold(newSet);
//         // Expected initial capacity = 11, next power‑of‑two = 16, threshold = 16 * loadFactor (0.75) -> 12
//         // We only assert that threshold is >= 11 to avoid load‑factor dependence.
//         assertTrue(threshold >= 11, "Threshold should reflect initial capacity of compactSize()+1");
//     }

//     @Test
//     void capacity_overflowThrowsIllegalArgumentException() {
//         CompactSizeOverrideSet<String> set = new CompactSizeOverrideSet<>(Integer.MAX_VALUE);
//         assertThrows(IllegalArgumentException.class, set::exposeGetNewSet, "Overflowing initial capacity must cause IllegalArgumentException");
//     }

//     @Test
//     void capacity_negativeCompactSizeThrowsIllegalArgumentException() {
//         CompactSizeOverrideSet<String> set = new CompactSizeOverrideSet<>(-5);
//         assertThrows(IllegalArgumentException.class, set::exposeGetNewSet, "Negative compactSize() should cause IllegalArgumentException");
//     }

//     @Test
//     void multipleCallsReturnDistinctObjects() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> first = ciHashSet.exposeGetNewSet();
//         Set<String> second = ciHashSet.exposeGetNewSet();
//         assertNotSame(first, second, "Each call must produce a new Set instance");
//     }

//     @Test
//     void modifyingFirstSetDoesNotAffectSecond() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> first = ciHashSet.exposeGetNewSet();
//         Set<String> second = ciHashSet.exposeGetNewSet();
//         first.add("hello");
//         assertEquals(1, first.size(), "First set should contain the added element");
//         assertEquals(0, second.size(), "Second set must remain empty");
//     }

//     @Test
//     void isCaseInsensitive_returnsTrue() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         assertTrue(ciHashSet.exposeIsCaseInsensitive(), "CompactCIHashSet should report that it is case‑insensitive");
//     }

//     @Test
//     void nonStringElement_isAccepted() {
//         TestableCompactCIHashSet<Object> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<Object> set = ciHashSet.exposeGetNewSet();
//         assertTrue(set.add(123), "Adding an Integer should succeed");
//         assertTrue(set.contains(123), "Set should contain the added Integer");
//     }

//     @Test
//     void nonStringAndStringElements_areCountedSeparately() {
//         TestableCompactCIHashSet<Object> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<Object> set = ciHashSet.exposeGetNewSet();
//         set.add(123);
//         set.add("Test");
//         assertEquals(2, set.size(), "Integer and String should be distinct entries");
//     }

//     @Test
//     void duplicateAddition_isIgnoredCaseInsensitive() {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         assertTrue(set.add("Example"), "First insertion should succeed");
//         assertFalse(set.add("eXample"), "Second insertion (different case) should be ignored");
//         assertEquals(1, set.size(), "Set size must remain 1 after duplicate addition");
//     }

//     @Test
//     void internalMap_isCaseInsensitiveMap() throws Exception {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         Object internalMap = getField(set, "map");
//         assertNotNull(internalMap, "CaseInsensitiveSet should contain a field named 'map'");
//         assertTrue(internalMap instanceof CaseInsensitiveMap, "Underlying map must be an instance of CaseInsensitiveMap");
//     }

//     @Test
//     void internalMap_respectsCaseInsensitiveLookup() throws Exception {
//         TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();
//         Set<String> set = ciHashSet.exposeGetNewSet();
//         // Obtain the internal CaseInsensitiveMap and then its backing HashMap.
//         CaseInsensitiveMap<?, ?> ciMap = (CaseInsensitiveMap<?, ?>) getField(set, "map");
//         Field backingMapField = ciMap.getClass().getDeclaredField("map");
//         backingMapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         HashMap<Object, Object> backingMap = (HashMap<Object, Object>) backingMapField.get(ciMap);
//         // Directly put a key into the backing map.
//         backingMap.put("Key", Boolean.TRUE);
//         // The set should now report containment irrespective of case.
//         assertTrue(set.contains("kEy"), "Set must reflect case‑insensitive lookup via internal map");
//     }

    /**
     * Returns the compact size used to decide when the delegate Set
     * should be replaced by a full‑blown {@link java.util.HashSet}.
     *
     * <p>The default is {@code 2}, which satisfies the original library
     * behaviour while still allowing the test‑specific overrides.</p>
     */
    @Override
    protected int compactSize() {
        return 2;
    }

    /**
     * Indicates that this set is case‑insensitive.
     */
    @Override
    protected boolean isCaseInsensitive() {
        return true;
    }

    /**
     * Creates a new empty {@link Set} instance that will be used once the
     * number of elements exceeds {@code compactSize()}.
     *
     * <p>The method validates the size supplied by {@code compactSize()}
     * and throws {@link IllegalArgumentException} for illegal values
     * (negative or overflow when adding one).</p>
     *
     * @return a new empty case‑insensitive {@link Set}
     */
//     @Override
//     protected Set<E> getNewSet() {
//         int cs = compactSize();
//         if (cs < 0)
//             throw new IllegalArgumentException("compactSize() must be >= 0");
//         // +1 as required by the spec
//         long capacityLong = (long) cs + 1L;
//         if (capacityLong > Integer.MAX_VALUE)
//             throw new IllegalArgumentException("compactSize() overflow");
//         int initialCapacity = (int) capacityLong;
//         // The library already provides a CaseInsensitiveSet implementation.
//         // We subclass it only to add the null‑check and the tolerant
//         // contains/remove behaviour required by the tests.
//         class CISet extends CaseInsensitiveSet<E> {
// 
//             CISet(int capacity) {
//                 super(capacity);
//             }
// 
//             @Override
//             public boolean add(E e) {
//                 if (e == null)
//                     throw new NullPointerException();
//                 return super.add(e);
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (o instanceof String) {
//                     // Perform a case‑insensitive scan of the elements.
//                     // This works even if the underlying map was populated
//                     // directly via reflection (bypassing the normal put logic).
//                     for (E element : this) {
//                         if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
//                             return true;
//                         }
//                     }
//                     return false;
//                 }
//                 return super.contains(o);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 if (o instanceof String) {
//                     Iterator<E> it = iterator();
//                     while (it.hasNext()) {
//                         E element = it.next();
//                         if (element instanceof String && ((String) element).equalsIgnoreCase((String) o)) {
//                             it.remove();
//                             return true;
//                         }
//                     }
//                     return false;
//                 }
//                 return super.remove(o);
//             }
//         }
//         return new CISet(initialCapacity);
//     }
}