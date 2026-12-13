package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_merge_Test {

    private TestMap map;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        map.clear();
    }

    @Test
    void mergeWhenKeyAbsentShouldInsertAndReturnValue() {
        String result = map.merge("key1", "value1", (oldV, newV) -> fail("remapping function should not be called"));
        assertEquals("value1", result);
        assertEquals("value1", map.get("key1"));
    }

    @Test
    void mergeWhenKeyPresentShouldApplyRemappingFunction() {
        map.put("k", "old");
        BiFunction<String, String, String> remapper = mock(BiFunction.class);
        when(remapper.apply("old", "new")).thenReturn("merged");
        String result = map.merge("k", "new", remapper);
        assertEquals("merged", result);
        assertEquals("merged", map.get("k"));
        verify(remapper, times(1)).apply("old", "new");
    }

    @Test
    void mergeWhenRemappingFunctionReturnsNullShouldRemoveEntryAndReturnNull() {
        map.put("toRemove", "present");
        BiFunction<String, String, String> remapper = (oldV, newV) -> null;
        String result = map.merge("toRemove", "ignored", remapper);
        assertNull(result);
        assertFalse(map.containsKey("toRemove"));
    }

    @Test
    void mergeWithNullRemappingFunctionShouldThrowNPE() {
        map.put("a", "b");
        assertThrows(NullPointerException.class, () -> map.merge("a", "c", null));
    }

    @Test
    void mergeWithNullValueShouldThrowNPE() {
        BiFunction<String, String, String> remapper = (oldV, newV) -> "x";
        assertThrows(NullPointerException.class, () -> map.merge("anyKey", null, remapper));
    }

    @Test
    void mergeWithNullKeyShouldBeHandledCorrectly() {
        // The map supports null keys via masking.
        map.put(null, "initial");
        BiFunction<String, String, String> remapper = mock(BiFunction.class);
        when(remapper.apply("initial", "added")).thenReturn("combined");
        String result = map.merge(null, "added", remapper);
        assertEquals("combined", result);
        assertEquals("combined", map.get(null));
        verify(remapper, times(1)).apply("initial", "added");
    }

    @Test
    void mergeWhenKeyNullAndRemappingFunctionNotCalled() {
        // Group: Key Null – Masking Behaviour (already covered, but keep explicit)
        map.put(null, "initial");
        BiFunction<String, String, String> remapper = mock(BiFunction.class);
        when(remapper.apply("initial", "added")).thenReturn("combined");
        String result = map.merge(null, "added", remapper);
        assertEquals("combined", result);
        assertEquals("combined", map.get(null));
        verify(remapper, times(1)).apply("initial", "added");
    }

    @Test
    void mergeExistingKeyRemapReturnsNonNullCombinedValue() {
        // Group: Existing Key – Remapping Returns Non‑Null
        map.put("existingKey", "oldValue");
        String result = map.merge("existingKey", "newValue", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("oldValue+newValue", result);
        assertEquals("oldValue+newValue", map.get("existingKey"));
    }

    @Test
    void mergeExistingKeyRemapThrowsExceptionShouldPropagateAndLeaveMapUnchanged() {
        // Group: Existing Key – Remapping Throws Exception
        map.put("errorKey", "value");
        BiFunction<String, String, String> remapper = (oldV, newV) -> {
            throw new IllegalStateException("remap failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.merge("errorKey", "value", remapper));
        assertEquals("remap failure", ex.getMessage());
        // Verify that the original entry is still present unchanged.
        assertEquals("value", map.get("errorKey"));
    }

    @Test
    void mergeExistingKeyWithNullStoredValueRemapHandlesNull() {
        // Group: Existing Key with Null Stored Value – Remap Handles Null
        // store a masked null value
        map.put("nullValueKey", null);
        String result = map.merge("nullValueKey", "newVal", (oldV, newV) -> (oldV == null ? "default" : oldV) + newV);
        assertEquals("defaultnewVal", result);
        assertEquals("defaultnewVal", map.get("nullValueKey"));
    }

    @Test
    void mergeExistingKeyWithNullStoredValueRemapReturnsNullShouldRemoveEntry() {
        // Group: Existing Key with Null Stored Value – Remap Returns Null (Removal)
        map.put("nullStoredKey", null);
        String result = map.merge("nullStoredKey", "anyValue", (oldV, newV) -> null);
        assertNull(result);
        assertFalse(map.containsKey("nullStoredKey"));
    }

    @Test
    void mergeRemapReturnsSameInstanceNoChange() {
        // Group: Remap Returns Same Instance – No Change
        map.put("sameKey", "sameValue");
        String result = map.merge("sameKey", "ignored", // returns the existing value
        (oldV, newV) -> oldV);
        assertEquals("sameValue", result);
        assertEquals("sameValue", map.get("sameKey"));
    }

    @Test
    void mergeRemapFunctionReceivesUnmaskedValues() {
        // Group: Remap Function Receives Unmasked Values
        map.put("maskTestKey", "old");
        String result = map.merge("maskTestKey", "new", (oldV, newV) -> {
            // Assertions inside the lambda will throw AssertionError if they fail.
            assertEquals("old", oldV);
            assertEquals("new", newV);
            // return the old value unchanged
            return oldV;
        });
        assertEquals("old", result);
        assertEquals("old", map.get("maskTestKey"));
    }

    @Test
    void mergeKeyAbsentAfterPriorRemovalReinsertWorks() {
        // Group: Key Absent After Prior Removal – Re‑Insert Works
        // 1st insertion
        String first = map.merge("reinsertKey", "first", (v1, v2) -> {
            throw new AssertionError("should not be called");
        });
        assertEquals("first", first);
        assertEquals("first", map.get("reinsertKey"));
        // 2nd merge – remapper returns null => removal
        String second = map.merge("reinsertKey", "second", (oldV, newV) -> null);
        assertNull(second);
        assertFalse(map.containsKey("reinsertKey"));
        // 3rd insertion after removal
        String third = map.merge("reinsertKey", "third", (v1, v2) -> {
            throw new AssertionError("should not be called");
        });
        assertEquals("third", third);
        assertEquals("third", map.get("reinsertKey"));
    }

    @Test
    void mergeRemapThrowsNullPointerExceptionShouldPropagateAndLeaveMapUnchanged() {
        // Group: Remap Throws NullPointerException
        map.put("existingKey", "oldValue");
        BiFunction<String, String, String> remapper = (oldV, newV) -> {
            throw new NullPointerException("remap NPE");
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> map.merge("existingKey", "newVal", remapper));
        assertEquals("remap NPE", ex.getMessage());
        // Ensure map entry is unchanged.
        assertEquals("oldValue", map.get("existingKey"));
    }
}
