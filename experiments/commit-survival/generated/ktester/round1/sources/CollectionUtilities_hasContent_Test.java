package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_hasContent_Test {

    /**
     * Supplies collections whose {@code isEmpty()} method throws different runtime exceptions.
     *
     * <p>Mockito is used to create a mock {@link Collection} that throws the desired exception
     * when {@code isEmpty()} is invoked. The mock still returns {@code false} for {@code isEmpty()}
     * in the normal flow, but the stubbed exception overrides that behavior.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionThrowingCollections() {
        // RuntimeException case
        Collection<?> runtimeEx = Mockito.mock(Collection.class);
        Mockito.when(runtimeEx.isEmpty()).thenThrow(new RuntimeException("isEmpty failed"));
        // UnsupportedOperationException case
        Collection<?> unsupportedEx = Mockito.mock(Collection.class);
        Mockito.when(unsupportedEx.isEmpty()).thenThrow(new UnsupportedOperationException("operation not supported"));
        // IllegalStateException case
        Collection<?> illegalStateEx = Mockito.mock(Collection.class);
        Mockito.when(illegalStateEx.isEmpty()).thenThrow(new IllegalStateException("illegal state"));
        return Stream.of(arguments(runtimeEx, RuntimeException.class), arguments(unsupportedEx, UnsupportedOperationException.class), arguments(illegalStateEx, IllegalStateException.class));
    }

    @Test
    void hasContent_NullCollection_ReturnsFalse() {
        // given
        Collection<?> col = null;
        // when
        boolean result = CollectionUtilities.hasContent(col);
        // then
        assertFalse(result, "hasContent should return false for a null collection");
    }

    @Test
    void hasContent_EmptyCollection_ReturnsFalse() {
        // given
        Collection<String> emptyList = new ArrayList<>();
        // when
        boolean result = CollectionUtilities.hasContent(emptyList);
        // then
        assertFalse(result, "hasContent should return false for an empty collection");
    }

    @Test
    void hasContent_NonEmptyArrayList_ReturnsTrue() {
        // given
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        // when
        boolean result = CollectionUtilities.hasContent(list);
        // then
        assertTrue(result, "hasContent should return true for a non‑empty List");
    }

    @Test
    void hasContent_NonEmptyLinkedHashSet_ReturnsTrue() {
        // given
        Set<String> set = new LinkedHashSet<>();
        set.add("alpha");
        // when
        boolean result = CollectionUtilities.hasContent(set);
        // then
        assertTrue(result, "hasContent should return true for a non‑empty Set");
    }

    @Test
    void hasContent_CollectionWithNullElements_ReturnsTrue() {
        // given
        List<Object> list = new ArrayList<>();
        // collection size is 1, even though element is null
        list.add(null);
        // when
        boolean result = CollectionUtilities.hasContent(list);
        // then
        assertTrue(result, "hasContent should return true when collection contains null elements but is not empty");
    }

    @Test
    void hasContent_SingleElementArrayAsList_ReturnsTrue() {
        // given
        Collection<String> col = Arrays.asList("element");
        // when
        boolean result = CollectionUtilities.hasContent(col);
        // then
        assertTrue(result, "hasContent should return true for a collection created via Arrays.asList with one element");
    }

    @ParameterizedTest(name = "{index}: throws {1}")
    @MethodSource("exceptionThrowingCollections")
    void hasContent_CollectionThrowsException_PropagatesException(Collection<?> col, Class<? extends RuntimeException> expectedException) {
        // when / then
        assertThrows(expectedException, () -> CollectionUtilities.hasContent(col), "hasContent should propagate the exception thrown by Collection.isEmpty()");
    }
}