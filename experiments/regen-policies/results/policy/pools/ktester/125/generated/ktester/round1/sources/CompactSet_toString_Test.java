package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_toString_Test {

    // -----------------------------------------------------------------
    private static class Obj {

        private final String repr;

        Obj(String repr) {
            this.repr = repr;
        }

        @Override
        public String toString() {
            return repr;
        }
    }

    // -----------------------------------------------------------------
    private static class BadToString {

        private final RuntimeException ex;

        BadToString(RuntimeException ex) {
            this.ex = ex;
        }

        @Override
        public String toString() {
            throw ex;
        }
    }

    @Test
    void toStringEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty(), "Set should be empty");
        assertEquals("[]", set.toString(), "Empty set must render as []");
    }

    @Test
    void toStringInsertionOrder() {
        CompactSet<String> set = CompactSet.<String>builder().insertionOrder().build();
        set.add("b");
        set.add("a");
        set.add("c");
        // Insertion order is preserved, the string representation must match.
        assertEquals("[b, a, c]", set.toString(), "Insertion‑ordered set should preserve element order in toString()");
    }

    @Test
    void toStringSortedOrder() {
        CompactSet<String> set = CompactSet.<String>builder().sortedOrder().build();
        set.add("zebra");
        set.add("apple");
        set.add("monkey");
        // Sorted order (natural ordering) – expect alphabetical order.
        assertEquals("[apple, monkey, zebra]", set.toString(), "Sorted set must present elements in natural order in toString()");
    }

    @Test
    void toStringCaseInsensitiveSorted() {
        CompactSet<String> set = CompactSet.<String>builder().caseSensitive(// case‑insensitive handling
        false).sortedOrder().build();
        set.add("Apple");
        set.add("banana");
        // duplicate under case‑insensitive semantics
        set.add("APPLE");
        // Duplicate should be ignored; order is alphabetical ignoring case.
        // The first inserted representation ("Apple") is retained.
        assertEquals("[Apple, banana]", set.toString(), "Case‑insensitive set must ignore case‑duplicates and keep original case");
    }

    @Test
    void toStringMatchesKeySetToString() {
        // Verify the contract: toString() delegates to the underlying map's keySet().
        CompactSet<Integer> set = new CompactSet<>();
        set.add(3);
        set.add(1);
        set.add(2);
        // The underlying map is a CompactMap; its keySet() uses the same ordering as the set.
        // Therefore the string must be identical to that of a standard LinkedHashSet with same insertion order.
        Set<Integer> expectedSet = new LinkedHashSet<>(Arrays.asList(3, 1, 2));
        String expected = expectedSet.toString();
        assertEquals(expected, set.toString(), "toString() must be identical to map.keySet().toString()");
    }

    // -----------------------------------------------------------------
    @Test
    void basicEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertEquals("[]", set.toString(), "Calling toString() on a newly created, empty CompactSet should return \"[]\".");
    }

    @Test
    void basicSingleElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        assertEquals("[a]", set.toString(), "After adding a single element \"a\" to the CompactSet, toString() must return \"[a]\".");
    }

    @Test
    void basicThreeElementsInsertionOrder() {
        CompactSet<String> set = CompactSet.<String>builder().insertionOrder().build();
        set.add("a");
        set.add("b");
        set.add("c");
        assertEquals("[a, b, c]", set.toString(), "When three distinct elements are added in order (\"a\", \"b\", \"c\"), toString() must preserve insertion order.");
    }

    @Test
    void basicNullElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add(null);
        assertEquals("[null]", set.toString(), "CompactSet allows null values. Adding a single null element should be reflected as \"[null]\".");
    }

    @Test
    void basicRemoveElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.remove("a");
        assertEquals("[b]", set.toString(), "After adding \"a\" and \"b\" then removing \"a\", toString() should reflect the current contents.");
    }

    @Test
    void basicBuilderPrepopulated() {
        // Builder does not expose an add() method; we build an empty set and then add.
        CompactSet<String> set = CompactSet.<String>builder().build();
        set.add("x");
        set.add("y");
        assertEquals("[x, y]", set.toString(), "Using the builder to create a CompactSet with elements \"x\" and \"y\" must result in \"[x, y]\".");
    }

    // -----------------------------------------------------------------
    @Test
    void duplicateSingleElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        // duplicate
        set.add("a");
        assertEquals("[a]", set.toString(), "Adding element \"a\" twice should not create a duplicate.");
    }

    @Test
    void duplicateMixedOrder() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        // duplicate
        set.add("a");
        assertEquals("[a, b]", set.toString(), "Adding \"a\", then \"b\", then \"a\" again should keep only the first occurrence of each element.");
    }

    // -----------------------------------------------------------------
    @Test
    void afterClear() {
        CompactSet<String> set = new CompactSet<>();
        set.add("one");
        set.add("two");
        set.add("three");
        set.clear();
        assertEquals("[]", set.toString(), "After populating the set and invoking clear(), toString() must reflect an empty set.");
    }

    // -----------------------------------------------------------------
    @Test
    void addAllSimple() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("p", "q", "r"));
        assertEquals("[p, q, r]", set.toString(), "Calling addAll() with [\"p\",\"q\",\"r\"] on an empty CompactSet should result in \"[p, q, r]\".");
    }

    @Test
    void addAllWithDuplicatesAndNull() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("u", null, "u", "v"));
        assertEquals("[u, null, v]", set.toString(), "addAll() with duplicates and a null must ignore the second duplicate and keep the null.");
    }

    // -----------------------------------------------------------------
    @Test
    void builderEmptySet() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertEquals("[]", set.toString(), "Using CompactSet.builder() without adding any elements should produce an empty set representation.");
    }

    @Test
    void customObjectToString() {
        CompactSet<Obj> set = new CompactSet<>();
        set.add(new Obj("Obj#1"));
        assertEquals("[Obj#1]", set.toString(), "A user‑defined object whose toString() returns \"Obj#1\" must be represented as \"[Obj#1]\".");
    }

    // -----------------------------------------------------------------
    @Test
    void mixedNullAndValues() {
        CompactSet<String> set = new CompactSet<>();
        set.add(null);
        set.add("a");
        // duplicate null – should be ignored
        set.add(null);
        set.add("b");
        assertEquals("[null, a, b]", set.toString(), "Adding null, then \"a\", another null, and finally \"b\" should keep only the first null and preserve order.");
    }

    // -----------------------------------------------------------------
    @Test
    void largeSetZeroToNinetyNine() {
        CompactSet<Integer> set = new CompactSet<>();
        for (int i = 0; i < 100; i++) {
            set.add(i);
        }
        // Build expected string using LinkedHashSet to guarantee same ordering format
        Set<Integer> expectedSet = new LinkedHashSet<>();
        for (int i = 0; i < 100; i++) expectedSet.add(i);
        assertEquals(expectedSet.toString(), set.toString(), "Large set (0‑99) must preserve insertion order and format correctly.");
    }

    @Test
    void elementToStringThrowsRuntimeException() {
        CompactSet<BadToString> set = new CompactSet<>();
        set.add(new BadToString(new RuntimeException("boom")));
        RuntimeException thrown = assertThrows(RuntimeException.class, set::toString, "RuntimeException from element's toString() must propagate.");
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void elementToStringThrowsIllegalStateException() {
        CompactSet<BadToString> set = new CompactSet<>();
        set.add(new BadToString(new IllegalStateException("illegal state")));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, set::toString, "IllegalStateException from element's toString() must propagate.");
        assertEquals("illegal state", thrown.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void toStringDelegatesToMapKeySet() throws Exception {
        // Create a real CompactSet instance
        CompactSet<String> set = new CompactSet<>();
        // Mock the internal CompactMap
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Set<String> fakeKeySet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        when(mockMap.keySet()).thenReturn(fakeKeySet);
        // Use reflection to replace the private 'map' field
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        // The toString() should now return the fakeKeySet's toString()
        assertEquals(fakeKeySet.toString(), set.toString(), "toString() must delegate to map.keySet().toString()");
        // Verify interaction
        verify(mockMap, times(1)).keySet();
    }
}
