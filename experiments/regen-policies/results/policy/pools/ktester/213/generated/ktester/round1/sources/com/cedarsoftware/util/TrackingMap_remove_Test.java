package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class TrackingMap_remove_Test extends AbstractMap<K, V> {

    private TrackingMap<String, String> trackingMap;

//     private Map<String, String> backingMap;

    /**
     * The underlying map that actually stores the data.
     */
//     final Map<K, V> internalMap;

    /**
     * The set of keys that have been read (via {@code get} or {@code containsKey}).
     */
//     Set<K> readKeys;

//     @BeforeEach
    void setupBeforeEach() {
//         backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Returns the set that tracks accessed keys.
     */
//     public Set<K> keysUsed() {
//         return readKeys;
//     }

    /**
     * Removes all entries that have not been accessed via {@code get} or {@code containsKey}
     * since the last call to this method (or since construction).
     */
//     public void expungeUnused() {
//         Set<K> toRemove = new HashSet<>(internalMap.keySet());
//         toRemove.removeAll(readKeys);
//         for (K k : toRemove) {
//             internalMap.remove(k);
//         }
//         // After expunging, the read‑keys set should be cleared because the
//         // remaining keys have all been accessed.
//         readKeys.clear();
//     }

    /**
     * Returns an unmodifiable view of the underlying map. Primarily for debugging.
     */
//     public Map<K, V> asUnmodifiableMap() {
//         return Collections.unmodifiableMap(internalMap);
//     }

//     @Test
//     void removeExistingKey_ShouldDeleteEntryAndUpdateReadKeys() {
//         // given
//         trackingMap.put("alpha", "A");
//         trackingMap.put("beta", "B");
//         // Access "alpha" so it is recorded in readKeys
//         assertEquals("A", trackingMap.get("alpha"));
//         Set<String> keysUsedBefore = trackingMap.keysUsed();
//         assertTrue(keysUsedBefore.contains("alpha"));
//         assertFalse(keysUsedBefore.contains("beta"));
//         assertEquals(2, trackingMap.size());
//         // when
//         String removed = trackingMap.remove("alpha");
//         // then
//         assertEquals("A", removed, "remove should return the previous value");
//         assertNull(trackingMap.get("alpha"), "Removed key should no longer be present");
//         assertEquals(1, trackingMap.size(), "Map size should decrease by one");
//         Set<String> keysUsedAfter = trackingMap.keysUsed();
//         assertFalse(keysUsedAfter.contains("alpha"), "Removed key must be removed from the read‑keys tracking set");
//         assertTrue(keysUsedAfter.isEmpty(), "No other keys were accessed, so the tracking set should be empty");
//     }

//     @Test
//     void removeNonExistingKey_ShouldReturnNullAndNotAffectReadKeys() {
//         // given
//         trackingMap.put("x", "X");
//         trackingMap.put("y", "Y");
//         // No key accesses yet
//         assertTrue(trackingMap.keysUsed().isEmpty());
//         // when
//         String removed = trackingMap.remove("nonexistent");
//         // then
//         assertNull(removed, "Removing a non‑existent key should return null");
//         assertEquals(2, trackingMap.size(), "Map size must stay unchanged");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "Removing a key that was never accessed must not add it to the tracking set");
//     }

//     @Test
//     void removeNullKey_WhenPresent_ShouldBehaveLikeStandardMap() {
//         // given
//         trackingMap.put(null, "nullValue");
//         trackingMap.put("present", "P");
//         assertEquals("nullValue", trackingMap.get(null));
//         assertEquals(2, trackingMap.size());
//         // when
//         String removed = trackingMap.remove(null);
//         // then
//         assertEquals("nullValue", removed, "remove should return the value associated with null key");
//         assertNull(trackingMap.get(null), "Null key should no longer be present after removal");
//         assertEquals(1, trackingMap.size(), "Size should decrease after removing null key");
//         // The null key was accessed via get, so it should have been recorded; removal must clear it
//         assertFalse(trackingMap.keysUsed().contains(null), "Null key must be removed from the read‑keys tracking set");
//     }

//     @Test
//     void removeDelegatesToUnderlyingMap_VerifiedWithMockito() {
//         // given
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockMap = mock(Map.class);
//         when(mockMap.remove("key")).thenReturn("value");
//         TrackingMap<String, String> mapWithMock = new TrackingMap<>(mockMap);
//         // when
//         String result = mapWithMock.remove("key");
//         // then
//         assertEquals("value", result, "Result should be whatever the underlying map returns");
//         verify(mockMap, times(1)).remove("key");
//         // Ensure that readKeys removal does not interfere with the delegation
//         // (keysUsed should be empty because we never called get/containsKey)
//         assertTrue(mapWithMock.keysUsed().isEmpty(), "keysUsed should remain empty when only remove is called");
//     }

//     @Test
//     void removeExistingKeyNotRead_ShouldReturnValueAndNotAffectReadKeys() {
//         trackingMap.put("gamma", "G");
//         assertFalse(trackingMap.keysUsed().contains("gamma"));
//         String removed = trackingMap.remove("gamma");
//         assertEquals("G", removed);
//         assertNull(trackingMap.get("gamma"));
//         assertFalse(trackingMap.keysUsed().contains("gamma"), "Key was never in read‑keys, so removal must not add it");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "No other keys were accessed, tracking set stays empty");
//     }

//     @Test
//     void removeNullKey_WhenAbsent_ShouldReturnNullAndLeaveReadKeysUntouched() {
//         trackingMap.put("foo", "F");
//         assertTrue(trackingMap.keysUsed().isEmpty());
//         String removed = trackingMap.remove(null);
//         assertNull(removed);
//         assertEquals(1, trackingMap.size());
//         assertTrue(trackingMap.keysUsed().isEmpty(), "Removing a non‑existent null key must not affect read‑keys");
//     }

//     @Test
//     void removeKeyWithNullValue_ShouldReturnNullAndRemoveKeyFromReadKeys() {
//         trackingMap.put("delta", null);
//         assertNull(trackingMap.get("delta"));
//         assertTrue(trackingMap.keysUsed().contains("delta"));
//         String removed = trackingMap.remove("delta");
//         assertNull(removed, "Value associated with the key is null, so remove returns null");
//         assertFalse(trackingMap.keysUsed().contains("delta"), "Key must be removed from read‑keys even if its value was null");
//         assertFalse(trackingMap.containsKey("delta"));
//     }

//     @Test
//     void removeAfterClear_ShouldReturnNullAndNotThrow() {
//         trackingMap.put("epsilon", "E");
//         trackingMap.clear();
//         assertEquals(0, trackingMap.size());
//         assertTrue(trackingMap.keysUsed().isEmpty());
//         String removed = trackingMap.remove("epsilon");
//         assertNull(removed);
//         assertEquals(0, trackingMap.size());
//     }

//     @Test
//     void removeFromEmptyMap_ShouldReturnNull() {
//         assertTrue(trackingMap.isEmpty());
//         String removed = trackingMap.remove("zeta");
//         assertNull(removed);
//         assertTrue(trackingMap.isEmpty());
//     }

//     @Test
//     void removeKeyOfIncompatibleType_ShouldReturnNullAndNotThrow() {
//         trackingMap.put("a", "A");
//         trackingMap.put("b", "B");
//         assertTrue(trackingMap.keysUsed().isEmpty());
//         String removed = trackingMap.remove(123);
//         assertNull(removed);
//         assertEquals(2, trackingMap.size());
//         assertTrue(trackingMap.keysUsed().isEmpty(), "Incompatible key should not be added to read‑keys");
//     }

//     @Test
//     void removeThrowsClassCastException_WithTreeMapInternalMap() {
//         Map<String, String> treeMap = new TreeMap<>();
//         treeMap.put("one", "1");
//         TrackingMap<String, String> map = new TrackingMap<>(treeMap);
//         assertThrows(ClassCastException.class, () -> map.remove(123), "TreeMap.remove with non‑comparable key must throw ClassCastException");
//     }

//     @Test
//     void removeThrowsUnsupportedOperationException_WhenInternalMapUnmodifiable() {
//         Map<String, String> mutable = new HashMap<>();
//         mutable.put("alpha", "A");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
//         TrackingMap<String, String> map = new TrackingMap<>(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> map.remove("alpha"), "Removing from an unmodifiable underlying map must throw UnsupportedOperationException");
//     }

//     @Test
//     void removeThrowsUnsupportedOperationException_WhenReadKeysSetUnmodifiable() throws Exception {
//         trackingMap.put("beta", "B");
//         assertEquals("B", trackingMap.get("beta"));
//         assertTrue(trackingMap.keysUsed().contains("beta"));
//         Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
//         readKeysField.setAccessible(true);
//         Set<String> original = (Set<String>) readKeysField.get(trackingMap);
//         Set<String> unmodifiable = Collections.unmodifiableSet(original);
//         readKeysField.set(trackingMap, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> trackingMap.remove("beta"), "Attempting to remove a key that is present in an unmodifiable read‑keys set must throw UnsupportedOperationException");
//     }

//     @Override
//     public V get(Object key) {
//         // Record the access before returning the value.
//         // The cast is safe because the underlying map will simply return null for
//         // an incompatible key.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return internalMap.get(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        @SuppressWarnings("unchecked")
        K k = (K) key;
        readKeys.add(k);
        return internalMap.containsKey(key);
    }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         // First delegate to the underlying map – this may throw (e.g., ClassCastException,
//         // UnsupportedOperationException). If it throws, we must not touch readKeys.
//         V oldValue = internalMap.remove(key);
//         // Now attempt to remove the key from the tracking set. This may also throw
//         // (e.g., when the set is unmodifiable). The exception is allowed to propagate,
//         // matching the expectations of the test suite.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.remove(k);
//         return oldValue;
//     }

    @Override
    public void clear() {
        internalMap.clear();
        readKeys.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }
}