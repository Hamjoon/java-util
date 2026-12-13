package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_remove_Test {

    /**
     * The set used in each test.
     */
    private Set<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh, empty CompactSet before each test.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set – not strictly required but makes the intent clear.
        set.clear();
        set = null;
    }

    @Test
    @DisplayName("remove(Object) returns true when element is present")
    void removeExistingElement() {
        // given
        assertTrue(set.add("alpha"));
        assertTrue(set.contains("alpha"));
        // when
        boolean removed = set.remove("alpha");
        // then
        assertTrue(removed, "remove should return true for an existing element");
        assertFalse(set.contains("alpha"), "set should no longer contain the removed element");
        assertTrue(set.isEmpty(), "set should be empty after removing the sole element");
    }

    @Test
    @DisplayName("remove(Object) returns false when element is absent")
    void removeNonExistingElement() {
        // given
        assertTrue(set.add("beta"));
        assertFalse(set.contains("gamma"));
        // when
        boolean removed = set.remove("gamma");
        // then
        assertFalse(removed, "remove should return false when the element is not present");
        assertTrue(set.contains("beta"), "existing elements must remain untouched");
        assertEquals(1, set.size(), "size must remain unchanged");
    }

    @Test
    @DisplayName("remove(null) behaves correctly on empty and non‑empty sets")
    void removeNullElement() {
        // empty set case
        assertFalse(set.remove(null), "remove(null) on an empty set must return false");
        // non‑empty set case
        assertTrue(set.add("delta"));
        assertFalse(set.remove(null), "remove(null) when null is not a member must return false");
        assertTrue(set.contains("delta"), "other elements must stay intact");
    }

    @Test
    @DisplayName("remove(Object) works correctly with multiple elements")
    void removeFromMultiElementSet() {
        // given
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add("three"));
        assertEquals(3, set.size());
        // when
        boolean removedTwo = set.remove("two");
        // then
        assertTrue(removedTwo, "remove should return true for an existing element");
        assertFalse(set.contains("two"));
        assertTrue(set.contains("one"));
        assertTrue(set.contains("three"));
        assertEquals(2, set.size(), "size must reflect the removal");
    }

    @Test
    @DisplayName("remove(Object) is case‑sensitive by default")
    void removeCaseSensitivity() {
        // given
        assertTrue(set.add("Apple"));
        assertTrue(set.add("apple"));
        assertEquals(2, set.size());
        // when
        boolean removedUpper = set.remove("Apple");
        // then
        assertTrue(removedUpper, "remove should succeed for the exact case");
        assertFalse(set.contains("Apple"));
        assertTrue(set.contains("apple"));
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("remove(Object) after iterator‑based clear")
    void removeAfterIteratorClear() {
        // Populate the set
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        assertTrue(set.add("z"));
        assertEquals(3, set.size());
        // Clear via iterator (mirrors the helper used in other tests)
        var iterator = set.iterator();
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
        assertTrue(set.isEmpty(), "set should be empty after iterator removal");
        // Removing anything now must return false
        assertFalse(set.remove("x"));
    }

    @ParameterizedTest(name = "remove existing element \"{0}\" returns true")
    @ValueSource(strings = { "apple", "banana", "cherry" })
    @DisplayName("remove(Object) returns true for various existing elements")
    void removeExistingElementParameterized(String element) {
        // given
        assertTrue(set.add(element), "add should succeed for element: " + element);
        assertTrue(set.contains(element), "set must contain the element before removal");
        // when
        boolean removed = set.remove(element);
        // then
        assertTrue(removed, "remove should return true for element: " + element);
        assertFalse(set.contains(element), "element must be absent after removal");
    }

    /**
     * <b>Group:</b> remove_nullKey
     *
     * <p>CompactMap does not allow {@code null} keys.  By injecting a mocked
     * {@link CompactMap} that throws {@link NullPointerException} when {@code remove(null)}
     * is invoked, we can verify that {@link CompactSet#remove(Object)} propagates the exception.</p>
     */
    @Test
    @DisplayName("remove(null) throws NullPointerException when underlying map disallows null keys")
    void removeNullKeyThrowsNPE(@Mock CompactMap<String, Object> mockMap) throws Exception {
        // Arrange: configure the mock to throw NPE on remove(null)
        when(mockMap.remove(null)).thenThrow(new NullPointerException("null keys not allowed"));
        // Use reflection to replace the private final 'map' field with the mock
        CompactSet<String> spySet = new CompactSet<>();
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(spySet, mockMap);
        // Act & Assert: the exception must be thrown and not swallowed
        assertThrows(NullPointerException.class, () -> spySet.remove(null), "remove(null) should propagate NullPointerException from CompactMap");
        // Verify that the mock's remove method was indeed called
        verify(mockMap, times(1)).remove(null);
    }
}
