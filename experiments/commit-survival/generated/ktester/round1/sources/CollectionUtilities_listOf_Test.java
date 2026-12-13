package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_listOf_Test {

    @Test
    void listOf_WithNullArray_ReturnsEmptyUnmodifiableList() {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Resulting list should be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()), "List should be unmodifiable");
    }

    @Test
    void listOf_WithEmptyArray_ReturnsEmptyUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf();
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Resulting list should be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add("test"), "List should be unmodifiable");
    }

    @Test
    void listOf_WithSingleElement_ReturnsUnmodifiableListContainingElement() {
        String element = "single";
        List<String> result = CollectionUtilities.listOf(element);
        assertEquals(1, result.size(), "List should contain exactly one element");
        assertEquals(element, result.get(0), "Element should match the supplied value");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "List should be unmodifiable");
    }

    @Test
    void listOf_WithMultipleElements_ReturnsUnmodifiableListInCorrectOrder() {
        Integer a = 1, b = 2, c = 3;
        List<Integer> result = CollectionUtilities.listOf(a, b, c);
        assertEquals(3, result.size(), "List should contain three elements");
        assertEquals(List.of(a, b, c), result, "Elements should be in the same order as supplied");
        assertThrows(UnsupportedOperationException.class, () -> result.add(4), "List should be unmodifiable");
    }

    @Test
    void listOf_DoesNotReflectChangesToOriginalArrayAfterCall() {
        String[] source = new String[] { "first", "second" };
        List<String> result = CollectionUtilities.listOf(source);
        // Modify the original array
        source[0] = "changed";
        // The list should retain the original values
        assertEquals("first", result.get(0), "List should not be affected by later changes to the source array");
        assertEquals("second", result.get(1), "List should retain the second original value");
    }

    @Test
    void listOf_WithDifferentTypes_ReturnsCorrectGenericList() {
        // Using a mix of types is not allowed by the generic signature, but we can test with a common supertype.
        Number[] numbers = new Number[] { 1, 2.5, 3L };
        List<Number> result = CollectionUtilities.listOf(numbers);
        assertEquals(3, result.size(), "List should contain three Number elements");
        assertEquals(List.of(1, 2.5, 3L), result, "Elements should match the supplied Number array");
    }

    /**
     * Verify that the method returns the *exact* shared empty list instance
     * when the var‑args argument is {@code null}.
     */
    @Test
    void listOf_NullArgument_ReturnsSharedEmptyListInstance() throws Exception {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        List<?> shared = getUnmodifiableEmptyListViaReflection();
        assertSame(shared, result, "Null argument should return the static unmodifiable empty list instance");
    }

    /**
     * Verify that the method returns the *exact* shared empty list instance
     * when an empty array is supplied.
     */
    @Test
    void listOf_EmptyArray_ReturnsSharedEmptyListInstance() throws Exception {
        List<String> result = CollectionUtilities.listOf();
        List<?> shared = getUnmodifiableEmptyListViaReflection();
        assertSame(shared, result, "Empty var‑args should return the static unmodifiable empty list instance");
    }

    /**
     * Ensure that {@code null} elements are preserved in the resulting list.
     */
    @Test
    void listOf_ArrayContainingNulls_PreservesNullElements() {
        List<String> result = CollectionUtilities.listOf((String) null, "beta", null);
        assertEquals(3, result.size(), "List size should be 3");
        assertNull(result.get(0), "First element should be null");
        assertEquals("beta", result.get(1), "Second element should be 'beta'");
        assertNull(result.get(2), "Third element should be null");
        assertThrows(UnsupportedOperationException.class, () -> result.add("new"), "Returned list must be unmodifiable even when it contains nulls");
    }

    /**
     * Verify that duplicate values are retained and order is preserved.
     */
    @Test
    void listOf_DuplicateElements_PreservesAllOccurrencesInOrder() {
        List<String> result = CollectionUtilities.listOf("dup", "dup", "unique");
        assertEquals(List.of("dup", "dup", "unique"), result, "Duplicate elements must appear in the same order as supplied");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "List must be unmodifiable");
    }

    @Test
    void listOf_Unmodifiable_AddOperationThrows() {
        List<String> result = CollectionUtilities.listOf("alpha", "beta");
        assertThrows(UnsupportedOperationException.class, () -> result.add("gamma"), "add() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_RemoveOperationThrows() {
        List<String> result = CollectionUtilities.listOf("alpha", "beta");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "remove() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_ClearOperationThrows() {
        List<String> result = CollectionUtilities.listOf("single");
        assertThrows(UnsupportedOperationException.class, result::clear, "clear() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_SetOperationThrows() {
        List<String> result = CollectionUtilities.listOf("first");
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, "new"), "set() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_IteratorRemoveThrows() {
        List<String> result = CollectionUtilities.listOf("one", "two");
        Iterator<String> it = result.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_RemoveAllThrows() {
        List<String> result = CollectionUtilities.listOf("a", "b", "c");
        assertThrows(UnsupportedOperationException.class, () -> result.removeAll(Collections.singleton("a")), "removeAll() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_RetainAllThrows() {
        List<String> result = CollectionUtilities.listOf("x", "y");
        assertThrows(UnsupportedOperationException.class, () -> result.retainAll(Collections.singleton("x")), "retainAll() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_Unmodifiable_AddAllThrows() {
        List<String> result = CollectionUtilities.listOf();
        assertThrows(UnsupportedOperationException.class, () -> result.addAll(Arrays.asList("x")), "addAll() on the shared empty list must throw UnsupportedOperationException");
    }

    /**
     * Retrieves the private static field {@code unmodifiableEmptyList}
     * from {@link CollectionUtilities} via reflection.
     *
     * @return the shared empty list instance used internally
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<?> getUnmodifiableEmptyListViaReflection() throws Exception {
        Field field = CollectionUtilities.class.getDeclaredField("unmodifiableEmptyList");
        field.setAccessible(true);
        return (List<?>) field.get(null);
    }
}
