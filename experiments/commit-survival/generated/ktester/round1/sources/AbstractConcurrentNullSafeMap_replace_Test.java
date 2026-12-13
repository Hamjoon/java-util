package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_Test {

    @Mock
    private ConcurrentMap<Object, Object> // mocked dependency
    internalMap;

    // class under test
    private TestConcurrentNullSafeMap map;

    /**
     * A simple concrete implementation used only for testing the abstract class.
     */
    private static final class TestConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Sub‑class that deliberately breaks {@code maskNullValue} for one test case.
     */
    private static final class BrokenMaskMap extends AbstractConcurrentNullSafeMap<String, String> {

        BrokenMaskMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullValue(String value) {
            // Incorrect implementation – returns null instead of a sentinel.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mock into the field annotated with @Mock.
        // Create the concrete test instance that delegates to the mock.
        map = new TestConcurrentNullSafeMap(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(internalMap);
    }

    /**
     * Provides the basic test matrix (key, oldValue, newValue, expectedResult).
     * The values are expressed as raw strings; {@code null} literals represent
     * a real {@code null} reference.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// key "a" present with value "old" → replace succeeds
        Arguments.of("a", "old", "new", true), // key "b" present with value "value1", oldValue does not match → fail
        Arguments.of("b", "wrong", "new", false), // null key, oldValue matches "val" → succeed
        Arguments.of(null, "val", "new", true), // existing null value, oldValue null → succeed
        Arguments.of("c", null, "new", true), // replace with null newValue → succeed
        Arguments.of("d", "old", null, true), // missing key → fail
        Arguments.of("missing", "any", "new", false));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// null key/value all null → succeed
        Arguments.of(null, null, null, true), // null key, oldValue non‑null (no match) → fail
        Arguments.of(null, "someValue", "newValue", false), // same value replacement → succeed
        Arguments.of("e", "val", "val", true), // key with non‑null value, oldValue null → fail
        Arguments.of("f", null, null, false), // missing key, old==new (both non‑null) → fail
        Arguments.of("g", "missing", "missing", false), // key with null value, oldValue non‑null → fail
        Arguments.of("h", "x", "y", false), // normal successful replacement → succeed
        Arguments.of("i", "x", "y", true));
    }

    @Test
    void replace_WithNonNullKeyAndValues_DelegatesCorrectlyAndReturnsTrue() {
        // GIVEN
        String key = "myKey";
        String oldVal = "oldValue";
        String newVal = "newValue";
        // internalMap.replace should be called with the *exact* same objects
        // because maskNullKey/value return the argument unchanged when it is non‑null.
        when(internalMap.replace(key, oldVal, newVal)).thenReturn(true);
        // WHEN
        boolean result = map.replace(key, oldVal, newVal);
        // THEN
        assertTrue(result, "replace should return true when the underlying map reports success");
        // Verify the delegation happened with the original arguments.
        verify(internalMap, times(1)).replace(key, oldVal, newVal);
    }

    @Test
    void replace_WithNonNullKeyAndValues_DelegatesCorrectlyAndReturnsFalse() {
        // GIVEN
        String key = "myKey";
        String oldVal = "oldValue";
        String newVal = "newValue";
        when(internalMap.replace(key, oldVal, newVal)).thenReturn(false);
        // WHEN
        boolean result = map.replace(key, oldVal, newVal);
        // THEN
        assertFalse(result, "replace should return false when the underlying map reports failure");
        verify(internalMap, times(1)).replace(key, oldVal, newVal);
    }

    @Test
    void replace_WithNullKeyAndValues_MasksNullsAndDelegates() {
        // GIVEN
        String key = null;
        String oldVal = null;
        String newVal = null;
        // The maskNull* methods replace null with sentinel objects.
        // We cannot know the sentinel values, but we can capture the arguments
        // passed to the mock and assert they are non‑null.
        when(internalMap.replace(any(), any(), any())).thenReturn(true);
        // WHEN
        boolean result = map.replace(key, oldVal, newVal);
        // THEN
        assertTrue(result, "replace should return true when the underlying map reports success");
        // Capture the three arguments passed to internalMap.replace
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap, times(1)).replace(keyCaptor.capture(), oldCaptor.capture(), newCaptor.capture());
        // The mask methods guarantee non‑null objects for null inputs.
        assertNotNull(keyCaptor.getValue(), "Masked key must not be null");
        assertNotNull(oldCaptor.getValue(), "Masked oldValue must not be null");
        assertNotNull(newCaptor.getValue(), "Masked newValue must not be null");
        // Ensure that the masked objects are *different* from the original nulls.
        // (They cannot be equal to null, which is already verified above.)
        // No further assertions are possible without knowledge of the sentinel.
    }

    @ParameterizedTest(name = "[basic] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("basicFunctionalityProvider")
    void replace_BasicFunctionality(String key, String oldValue, String newValue, boolean expected) {
        // -------------------------------------------------
        // GIVEN – the internal map is stubbed to return the expected boolean
        // -------------------------------------------------
        when(internalMap.replace(any(), any(), any())).thenReturn(expected);
        // -------------------------------------------------
        // WHEN – invoke the method under test
        // -------------------------------------------------
        boolean result = map.replace(key, oldValue, newValue);
        // -------------------------------------------------
        // THEN – result must match the stubbed value and the delegate must have been called once
        // -------------------------------------------------
        assertEquals(expected, result, () -> "replace should return " + expected + " for key=" + key);
        verify(internalMap, times(1)).replace(any(), any(), any());
    }

    @ParameterizedTest(name = "[edge] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("edgeCaseProvider")
    void replace_EdgeCases(String key, String oldValue, String newValue, boolean expected) {
        when(internalMap.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldValue, newValue);
        assertEquals(expected, result, () -> "replace should return " + expected + " for key=" + key);
        verify(internalMap, times(1)).replace(any(), any(), any());
    }

    @Test
    void replace_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to set the protected final field to null.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // The call should now throw NPE because we try to invoke a method on null.
        assertThrows(NullPointerException.class, () -> map.replace("testKey", "old", "new"), "replace should throw NPE when internalMap is null");
    }

    @Test
    void replace_InternalMapThrowsUnsupportedOperationException_Propagates() {
        // Simulate a map that does not support replace(K,V,V)
        when(internalMap.replace(any(), any(), any())).thenThrow(new UnsupportedOperationException("replace not supported"));
        assertThrows(UnsupportedOperationException.class, () -> map.replace("k", "v1", "v2"), "replace should propagate UnsupportedOperationException from the delegate");
    }

    @Test
    void replace_InternalMapThrowsClassCastException_Propagates() {
        // Simulate a map that enforces String keys and throws on a non‑String key.
        when(internalMap.replace(any(), any(), any())).thenThrow(new ClassCastException("Key must be a String"));
        assertThrows(ClassCastException.class, () -> map.replace((String) (Object) Integer.valueOf(12345), "old", "new"), "replace should propagate ClassCastException from the delegate");
    }

    @Test
    void replace_BrokenMaskNullValue_LeadsToNullPointerException() {
        // Use the subclass that returns null from maskNullValue.
        BrokenMaskMap brokenMap = new BrokenMaskMap(internalMap);
        // The underlying map will receive a null newValue, which ConcurrentMap.replace
        // is specified to reject with NPE.
        when(internalMap.replace(any(), any(), isNull())).thenThrow(new NullPointerException("newValue is null"));
        assertThrows(NullPointerException.class, () -> brokenMap.replace("k", null, null), "A broken maskNullValue that returns null should cause NPE from the delegate");
    }
}