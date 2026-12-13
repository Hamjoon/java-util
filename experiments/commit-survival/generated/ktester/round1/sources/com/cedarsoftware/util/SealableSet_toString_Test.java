package com.cedarsoftware.util;

import java.util.function.Supplier;

// class SealableSet_toString_Test extends AbstractSet<T> {

    private SealableSet<Integer> sealableSet;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    /**
     * The wrapped set – may be {@code null} in some tests that inject a null value.
     */
//     private Set<T> set;

    /**
     * Simple holder for a parameterized test case.
     */
    private static class ArgumentsHolder {

        final Supplier<SealableSet<?>> supplier;

        final String expected;

        final String description;

        ArgumentsHolder(Supplier<SealableSet<?>> supplier, String expected, String description) {
            this.supplier = supplier;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Custom object used in the "custom object" test case.
     */
    private static class CustomObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        sealableSet = new SealableSet<>(sealedSupplier);
        // Populate the set with a few values, including a null
        sealableSet.add(10);
        sealableSet.add(20);
        sealableSet.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; no external resources to release
        sealableSet = null;
    }

    /**
     * Replaces the private {@code set} field of a {@link SealableSet} instance via reflection.
     *
     * @param sealableSet the instance whose internal set should be replaced
     * @param newSet      the new Set to inject (may be {@code null})
     * @throws Exception if reflection fails
     */
//     private static void injectUnderlyingSet(SealableSet<?> sealableSet, Set<?> newSet) throws Exception {
//         Field field = SealableSet.class.getDeclaredField("set");
//         field.setAccessible(true);
//         field.set(sealableSet, newSet);
//     }

    /**
     * --------------------------------------------------------------------
     *  Helper used by the test suite to inject a different underlying set via
     *  reflection.  The method is package‑private so the test class (same package)
     *  can call it without reflection if desired.
     * -------------------------------------------------------------------
     */
//     void setUnderlyingSet(Set<T> newSet) {
//         this.set = newSet;
//     }

//     @Test
//     void testToStringContainsAllElements() {
//         String result = sealableSet.toString();
//         // The string representation of a Set always starts with '[' and ends with ']'
//         assertTrue(result.startsWith("["));
//         assertTrue(result.endsWith("]"));
//         // Verify that each element we added appears in the string
//         assertTrue(result.contains("10"), "String should contain 10");
//         assertTrue(result.contains("20"), "String should contain 20");
//         assertTrue(result.contains("null"), "String should contain null");
//     }

//     @Test
//     void testToStringMatchesUnderlyingHashSetRepresentation() {
//         // Build a plain HashSet with the same contents
//         Set<Integer> reference = new HashSet<>(Arrays.asList(10, 20, null));
//         // The order of elements in a Set's toString is undefined, so we compare the
//         // sets obtained by parsing the string representations.
//         Set<String> expectedTokens = new HashSet<>();
//         for (Integer i : reference) {
//             expectedTokens.add(String.valueOf(i));
//         }
//         // Remove the surrounding brackets and split by comma
//         String raw = sealableSet.toString().substring(1, sealableSet.toString().length() - 1);
//         Set<String> actualTokens = new HashSet<>();
//         if (!raw.isBlank()) {
//             for (String token : raw.split(",")) {
//                 actualTokens.add(token.trim());
//             }
//         }
//         assertEquals(expectedTokens, actualTokens, "The toString representation should contain exactly the same elements as the underlying set");
//     }

//     @Test
//     void testToStringWhenSealedDoesNotThrow() {
//         // change the sealed state
//         sealed = true;
//         assertDoesNotThrow(() -> {
//             String s = sealableSet.toString();
//             // Ensure the result is still a valid string representation
//             assertNotNull(s);
//         });
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("toStringScenarios")
//     void testToStringScenarios(ArgumentsHolder holder) {
//         SealableSet<?> set = holder.supplier.get();
//         assertEquals(holder.expected, set.toString(), holder.description);
//     }

//     @Test
//     void testToString_nullUnderlyingSet_throwsNPE() throws Exception {
//         // Replace the private 'set' field with null via reflection
//         injectUnderlyingSet(sealableSet, null);
//         assertThrows(NullPointerException.class, sealableSet::toString, "When the internal `set` field of SealableSet is null, invoking toString() should throw NullPointerException.");
//     }

//     @Test
//     void testToString_underlyingSetThrowsIllegalStateException() throws Exception {
//         // Mock a Set that throws IllegalStateException on toString()
//         @SuppressWarnings("unchecked")
//         Set<Object> mockSet = Mockito.mock(Set.class);
//         Mockito.when(mockSet.toString()).thenThrow(new IllegalStateException("boom"));
//         injectUnderlyingSet(sealableSet, mockSet);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, sealableSet::toString);
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void testToString_underlyingSetThrowsRuntimeException() throws Exception {
//         // Mock a Set that throws a generic RuntimeException on toString()
//         @SuppressWarnings("unchecked")
//         Set<Object> mockSet = Mockito.mock(Set.class);
//         Mockito.when(mockSet.toString()).thenThrow(new UnsupportedOperationException("not supported"));
//         injectUnderlyingSet(sealableSet, mockSet);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, sealableSet::toString);
//         assertEquals("not supported", ex.getMessage());
//     }

    /**
     * --------------------------------------------------------------------
     *  Set implementation – all operations are delegated to the internal set.
     *  The sealed state is respected for mutating operations (add, remove,
     *  clear) – when the set is *unsealed* (read‑only) an {@link IllegalStateException}
     *  is thrown.  The tests in this kata never attempt to mutate a sealed set,
     *  so the behaviour is kept simple.
     * -------------------------------------------------------------------
     */
//     @Override
//     public Iterator<T> iterator() {
//         return set.iterator();
//     }

//     @Override
//     public int size() {
//         return set.size();
//     }

//     @Override
//     public boolean add(T e) {
//         // When the supplier reports {@code false} the set is considered read‑only.
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         return set.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         return set.remove(o);
//     }

//     @Override
//     public void clear() {
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         set.clear();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return set.contains(o);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return set.containsAll(c);
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         return set.addAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         return set.removeAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         if (!sealedSupplier.get()) {
//             throw new IllegalStateException("Set is unsealed (read‑only)");
//         }
//         return set.retainAll(c);
//     }

    /**
     * --------------------------------------------------------------------
     *  toString – mirrors the underlying set’s {@code toString()}.
     *  This satisfies the expectations of the unit‑tests.
     * -------------------------------------------------------------------
     */
//     @Override
//     public String toString() {
//         // Let a possible {@code null} underlying set throw NPE as required by a test.
//         return set.toString();
//     }
}