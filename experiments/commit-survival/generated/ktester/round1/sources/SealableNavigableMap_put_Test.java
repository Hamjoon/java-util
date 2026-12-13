package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_put_Test {

    // for closing @Mock resources
    private static AutoCloseable mocks;

    private SealableNavigableMap<String, Integer> sealableMap;

    // the real map used by the SUT
    private NavigableMap<String, Integer> delegateMap;

    // mutable flag used by the Supplier
    private boolean sealed;

    @Mock
    private Supplier<Boolean> // mocked supplier to control sealed state
    sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Mockito mock infrastructure.
        mocks = MockitoAnnotations.openMocks(this);
        // Default to an unsealed map.
        sealed = false;
        when(sealedSupplier.get()).thenAnswer(invocation -> sealed);
        // Use a real ConcurrentNavigableMapNullSafe as the delegate so that
        // we can verify its behaviour without mocking its internals.
        delegateMap = new ConcurrentNavigableMapNullSafe<>();
        delegateMap.put("one", 1);
        delegateMap.put("two", 2);
        delegateMap.put("three", 3);
        // Create the SUT using the constructor that receives an existing map.
        sealableMap = new SealableNavigableMap<>(delegateMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release the mock resources.
        mocks.close();
        // Help GC – not strictly required but keeps the test tidy.
        sealableMap = null;
        delegateMap = null;
    }

    /* --------------------------------------------------------------------- */
    private SealableNavigableMap<String, Integer> createMap(NavigableMap<String, Integer> delegate) {
        return new SealableNavigableMap<>(delegate, sealedSupplier);
    }

    @Test
    void putWhenUnsealedAddsNewEntryAndReturnsNull() {
        // given: map is unsealed (default) and does not contain key "four"
        assertFalse(sealedSupplier.get(), "Map must start unsealed");
        assertNull(sealableMap.get("four"));
        // when: we add a new entry
        Integer previous = sealableMap.put("four", 4);
        // then: the previous value is null and the entry is present
        assertNull(previous, "Previous value for a new key must be null");
        assertEquals(4, sealableMap.get("four"));
        assertTrue(sealableMap.containsKey("four"));
        assertEquals(4, delegateMap.get("four"));
    }

    @Test
    void putWhenUnsealedReplacesExistingValueAndReturnsOldValue() {
        // given: key "two" already maps to 2
        assertEquals(2, sealableMap.get("two"));
        // when: we replace the value
        Integer previous = sealableMap.put("two", 20);
        // then: the method returns the old value and the map reflects the new one
        assertEquals(2, previous);
        assertEquals(20, sealableMap.get("two"));
        assertEquals(20, delegateMap.get("two"));
    }

    @Test
    void putWhenSealedThrowsUnsupportedOperationException() {
        // given: seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Supplier must report sealed");
        // when / then: any mutating put must fail
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("any", 99));
    }

    @Test
    void putDelegatesToUnderlyingMap() {
        // given: a spy around the delegate map to capture the call
        NavigableMap<String, Integer> spyDelegate = spy(delegateMap);
        SealableNavigableMap<String, Integer> mapWithSpy = new SealableNavigableMap<>(spyDelegate, sealedSupplier);
        // when
        mapWithSpy.put("alpha", 10);
        // then: verify that the delegate's put method was invoked exactly once
        verify(spyDelegate, times(1)).put("alpha", 10);
    }

    @Test
    void putAllowsNullKeyAndNullValueWhenUnsealed() {
        // given: map is unsealed
        assertFalse(sealedSupplier.get());
        // when: we store a null key/value pair
        Integer previous = sealableMap.put(null, null);
        // then: previous must be null and the entry is stored
        assertNull(previous);
        assertTrue(sealableMap.containsKey(null));
        assertNull(sealableMap.get(null));
    }

    @Test
    void constructorWithOnlySupplierCreatesEmptyMapThatAcceptsPuts() {
        // given: a fresh map created with the Supplier‑only constructor
        SealableNavigableMap<String, Integer> emptyMap = new SealableNavigableMap<>(sealedSupplier);
        // when: we put a value
        Integer previous = emptyMap.put("first", 1);
        // then: previous is null and the entry is present
        assertNull(previous);
        assertEquals(1, emptyMap.get("first"));
        assertTrue(emptyMap.containsKey("first"));
    }

    @Test
    void putWhenSealedAfterEarlierMutationsDoesNotAffectExistingEntries() {
        // given: map is initially unsealed and we add an entry
        sealableMap.put("temp", 42);
        assertEquals(42, sealableMap.get("temp"));
        // when: we seal the map and attempt another put
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("another", 99));
        // then: the previously added entry remains unchanged
        assertEquals(42, sealableMap.get("temp"));
        assertFalse(sealableMap.containsKey("another"));
    }

    @Test
    void putWhenNotSealed_InsertsNewEntry_ReturnsNull() {
        // given: map is unsealed and does not contain "alpha"
        assertFalse(sealedSupplier.get());
        assertNull(sealableMap.get("alpha"));
        // when
        Integer previous = sealableMap.put("alpha", 123);
        // then
        assertNull(previous, "Previous value for a brand‑new key must be null");
        assertEquals(123, sealableMap.get("alpha"));
    }

    @Test
    void putWhenNotSealed_InsertsSecondDistinctEntry_ReturnsNull() {
        // given: map already contains "alpha"
        sealableMap.put("alpha", 123);
        assertEquals(123, sealableMap.get("alpha"));
        // when
        Integer previous = sealableMap.put("beta", 456);
        // then
        assertNull(previous, "Inserting a distinct new key should return null");
        assertEquals(456, sealableMap.get("beta"));
    }

    @Test
    void putWhenNotSealed_UpdatesExistingKey_ReturnsOldValue() {
        // given
        sealableMap.put("alpha", 123);
        assertEquals(123, sealableMap.get("alpha"));
        // when
        Integer previous = sealableMap.put("alpha", 999);
        // then
        assertEquals(123, previous, "The method must return the previous value");
        assertEquals(999, sealableMap.get("alpha"));
    }

    @Test
    void putWhenNotSealed_NullKey_PropagatesNullPointerException() {
        // TreeMap does not allow null keys, so we need a TreeMap‑backed instance.
        NavigableMap<String, Integer> treeMap = new TreeMap<>();
        SealableNavigableMap<String, Integer> map = createMap(treeMap);
        // when / then
        assertThrows(NullPointerException.class, () -> map.put(null, 777), "Putting a null key into a TreeMap‑backed map must throw NPE");
    }

    @Test
    void putWhenSealed_NewEntry_ThrowsIllegalStateException() {
        // given: seal the map
        sealed = true;
        assertTrue(sealedSupplier.get());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealableMap.put("gamma", 321));
        assertNotNull(ex.getMessage());
    }

    @Test
    void putWhenSealed_UpdateExistingKey_ThrowsIllegalStateException() {
        // given: an existing entry and a sealed map
        sealableMap.put("alpha", 123);
        sealed = true;
        assertTrue(sealedSupplier.get());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealableMap.put("alpha", 111));
        assertNotNull(ex.getMessage());
        // ensure the original value is untouched
        assertEquals(123, sealableMap.get("alpha"));
    }

    @Test
    void putNullValue_NewEntry_ReturnsNull() {
        // given: map is unsealed
        assertFalse(sealedSupplier.get());
        // when
        Integer previous = sealableMap.put("delta", null);
        // then
        assertNull(previous, "Inserting a null value for a new key should return null");
        assertTrue(sealableMap.containsKey("delta"));
        assertNull(sealableMap.get("delta"));
    }

    @Test
    void putNullValue_ReplaceExisting_ReturnsOldValue() {
        // given: an existing non‑null entry
        sealableMap.put("beta", 456);
        assertEquals(456, sealableMap.get("beta"));
        // when
        Integer previous = sealableMap.put("beta", null);
        // then
        assertEquals(456, previous, "Replacing a non‑null value with null must return the old value");
        assertTrue(sealableMap.containsKey("beta"));
        assertNull(sealableMap.get("beta"));
    }

    @Test
    void putIncompatibleKey_Integer_ThrowsClassCastException() {
        // TreeMap<String, Integer> will reject an Integer key.
        NavigableMap<String, Integer> treeMap = new TreeMap<>();
        SealableNavigableMap<String, Integer> map = createMap(treeMap);
        // when / then
        assertThrows(ClassCastException.class, () -> map.put((String) (Object) 12345, 777), "Using an Integer key on a String‑keyed TreeMap must throw CCE");
    }

    @Test
    void putIncompatibleKey_NonComparableObject_ThrowsClassCastException() {
        // TreeMap<String, Integer> will reject a non‑String, non‑Comparable key.
        NavigableMap<String, Integer> treeMap = new TreeMap<>();
        SealableNavigableMap<String, Integer> map = createMap(treeMap);
        Object badKey = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> map.put((String) badKey, 0), "Using a non‑String key on a String‑keyed TreeMap must throw CCE");
    }

    @Test
    void putWhenSealed_NewEntry_ThrowsUnsupportedOperationException() {
        // given: seal the map
        sealed = true;
        assertTrue(sealedSupplier.get());
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("gamma", 321));
        assertNotNull(ex.getMessage());
    }

    @Test
    void putWhenSealed_UpdateExistingKey_ThrowsUnsupportedOperationException() {
        // given: an existing entry and a sealed map
        sealableMap.put("alpha", 123);
        sealed = true;
        assertTrue(sealedSupplier.get());
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("alpha", 111));
        assertNotNull(ex.getMessage());
        // ensure the original value is untouched
        assertEquals(123, sealableMap.get("alpha"));
    }
}
