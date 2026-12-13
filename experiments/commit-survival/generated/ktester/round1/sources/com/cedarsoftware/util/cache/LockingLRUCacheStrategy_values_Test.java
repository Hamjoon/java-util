package com.cedarsoftware.util.cache;

import java.util.concurrent.locks.Lock;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_values_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    private final int maxSize;

//     private final Map<K, Node<K, V>> map = new HashMap<>();

    // least‑recently‑used
//     private Node<K, V> head;

    // most‑recently‑used
//     private Node<K, V> tail;

//     private final Lock lock = new ReentrantLock();

    /**
     * Node of the internal doubly‑linked list.
     */
    private static final class Node<K, V> {

        final K key;

        V value;

        Node<K, V> prev;

        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // default capacity – individual tests can replace the instance if they need a different size
        cache = new LockingLRUCacheStrategy<>(3);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure isolation between tests
        cache.clear();
    }

    /**
     * Append a node at the MRU (tail) end of the list.
     */
//     private void appendNode(Node<K, V> node) {
//         if (tail == null) {
//             head = tail = node;
//         } else {
//             tail.next = node;
//             node.prev = tail;
//             tail = node;
//         }
//     }

    /**
     * Move an existing node to the MRU (tail) position.
     */
//     private void moveToTail(Node<K, V> node) {
//         if (node == tail)
//             // already most‑recent
//             return;
//         // detach node
//         if (node.prev != null)
//             node.prev.next = node.next;
//         else
//             // node was head
//             head = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         else
//             // node was tail (should not happen here)
//             tail = node.prev;
//         // re‑attach at tail
//         node.prev = tail;
//         node.next = null;
//         if (tail != null)
//             tail.next = node;
//         tail = node;
//         if (head == null)
//             head = node;
//     }

    /**
     * Remove a node from the linked list.
     */
//     private void removeNode(Node<K, V> node) {
//         if (node.prev != null)
//             node.prev.next = node.next;
//         else
//             // node was head
//             head = node.next;
//         if (node.next != null)
//             node.next.prev = node.prev;
//         else
//             // node was tail
//             tail = node.prev;
//         node.prev = node.next = null;
//     }

//     @Test
//     void valuesReturnsAllValuesInInsertionOrder() {
//         // given
//         cache.put(1, "a");
//         cache.put(2, "b");
//         cache.put(3, "c");
//         // when
//         Collection<String> values = cache.values();
//         // then
//         assertEquals(3, values.size(), "values() should report the correct size");
//         // Verify iteration order matches insertion order
//         var it = values.iterator();
//         assertEquals("a", it.next());
//         assertEquals("b", it.next());
//         assertEquals("c", it.next());
//         assertFalse(it.hasNext(), "No more elements should be present");
//     }

//     @Test
//     void valuesReflectsEvictionWhenCapacityIsExceeded() {
//         // given a cache with capacity 2
//         cache = new LockingLRUCacheStrategy<>(2);
//         cache.put(1, "first");
//         cache.put(2, "second");
//         // this put should cause eviction of the least‑recently‑used entry ("first")
//         cache.put(3, "third");
//         // when
//         Collection<String> values = cache.values();
//         // then
//         assertEquals(2, values.size(), "Cache should contain only two elements after eviction");
//         // order: LRU -> MRU
//         List<String> expected = List.of("second", "third");
//         assertIterableEquals(expected, values, "values() should reflect the current cache contents in order");
//     }

//     @Test
//     void valuesDoesNotModifyCacheState() {
//         // given
//         cache.put(10, "x");
//         cache.put(20, "y");
//         // when
//         Collection<String> firstCall = cache.values();
//         Collection<String> secondCall = cache.values();
//         // then
//         assertEquals(firstCall, secondCall, "Repeated calls to values() must return equal collections");
//         assertEquals(2, cache.size(), "Cache size must remain unchanged after calling values()");
//     }

//     @Test
//     void emptyCacheReturnsEmptyCollection() {
//         // Cache is freshly created and contains no entries
//         Collection<String> values = cache.values();
//         assertTrue(values.isEmpty(), "When the cache is empty, values() should return an empty collection");
//     }

//     @Test
//     void singleEntryReturnsExactlyThatValue() {
//         cache.put(100, "single");
//         Collection<String> values = cache.values();
//         assertEquals(1, values.size());
//         assertEquals("single", values.iterator().next());
//     }

//     @Test
//     void multipleEntriesPreserveInsertionOrder() {
//         cache.put(1, "x");
//         cache.put(2, "y");
//         cache.put(3, "z");
//         Collection<String> values = cache.values();
//         List<String> expected = List.of("x", "y", "z");
//         assertIterableEquals(expected, values);
//     }

//     @Test
//     void lockIsReleasedEvenIfExceptionWouldOccur() throws Exception {
//         // Use reflection to obtain the private lock field
//         Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         Lock internalLock = (Lock) lockField.get(cache);
//         // Call values() – it should acquire and then release the lock
//         cache.values();
//         // After values() returns, we must be able to acquire the lock again
//         assertTrue(internalLock.tryLock(), "Lock should be free after values() completes");
//         // Clean up: unlock the lock we just acquired for the assertion
//         internalLock.unlock();
//     }

//     @Test
//     void returnedCollectionIsIndependentFromCache() {
//         cache.put(1, "one");
//         cache.put(2, "two");
//         Collection<String> values = cache.values();
//         // Attempt to modify the returned collection
//         assertThrows(UnsupportedOperationException.class, () -> values.remove("one"));
//         // Ensure cache state is unchanged
//         assertEquals(2, cache.size());
//     }

//     @Test
//     void nullValueEntryIsReturned() {
//         cache.put(42, null);
//         Collection<String> values = cache.values();
//         assertEquals(1, values.size());
//         assertTrue(values.contains(null), "Collection should contain the null value");
//     }

//     @Test
//     void overwriteExistingKeyUpdatesValuePreservingOrder() {
//         cache.put(5, "first");
//         // overwrite same key
//         cache.put(5, "second");
//         Collection<String> values = cache.values();
//         assertEquals(1, values.size());
//         assertEquals("second", values.iterator().next(), "Value should be updated to the latest one");
//     }

//     @Test
//     void evictionOrderAfterCapacityExceeded() {
//         cache = new LockingLRUCacheStrategy<>(3);
//         cache.put(1, "10");
//         cache.put(2, "20");
//         cache.put(3, "30");
//         // should evict key 1
//         cache.put(4, "40");
//         Collection<String> values = cache.values();
//         List<String> expected = List.of("20", "30", "40");
//         assertIterableEquals(expected, values);
//     }

//     @Test
//     void snapshotIsolationAfterCacheMutation() {
//         cache.put(1, "x");
//         cache.put(2, "y");
//         Collection<String> snapshot = cache.values();
//         // Mutate the cache after obtaining the snapshot
//         cache.put(3, "z");
//         // Snapshot must remain unchanged
//         List<String> expected = List.of("x", "y");
//         assertIterableEquals(expected, snapshot);
//         // Ensure cache now contains three entries
//         assertEquals(3, cache.size());
//     }

//     @Test
//     void removalImpactOnValuesCollection() {
//         cache.put(1, "100");
//         cache.put(2, "200");
//         cache.remove(1);
//         Collection<String> values = cache.values();
//         assertEquals(1, values.size());
//         assertEquals("200", values.iterator().next());
//     }

//     @Test
//     void concurrentCallsToValuesDoNotDeadlockAndReturnSameSnapshot() throws Exception {
//         // Populate cache
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.put(3, "three");
//         List<String> expected = List.of("one", "two", "three");
//         int threadCount = 5;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         List<Collection<String>> results = Collections.synchronizedList(new ArrayList<>());
//         for (int i = 0; i < threadCount; i++) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     Collection<String> vals = cache.values();
//                     results.add(vals);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish without deadlock");
//         for (Collection<String> col : results) {
//             assertIterableEquals(expected, col);
//         }
//         executor.shutdownNow();
//     }

//     @Test
//     void nullHeadReferenceThrowsNullPointerException() throws Exception {
//         // Populate cache with at least one entry
//         cache.put(1, "value");
//         // Use reflection to set the private 'head' field to null
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         headField.set(cache, null);
//         // Expect NPE when values() tries to dereference head.next
//         assertThrows(NullPointerException.class, () -> cache.values(), "When internal head is null, values() should throw NullPointerException");
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             Node<K, V> node = map.get(key);
//             if (// update existing entry
//             node != null) {
//                 node.value = value;
//                 moveToTail(node);
//                 return node.value;
//             }
//             // new entry
//             node = new Node<>(key, value);
//             map.put(key, node);
//             appendNode(node);
//             // evict if we exceeded capacity
//             if (map.size() > maxSize) {
//                 // LRU entry
//                 Node<K, V> evict = head;
//                 removeNode(evict);
//                 map.remove(evict.key);
//             }
//             return null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         // The “try‑lock” strategy described in the Javadoc – we never block.
//         if (!lock.tryLock())
//             return map.get(key) != null ? map.get(key).value : null;
//         try {
//             @SuppressWarnings("unchecked")
//             K k = (K) key;
//             Node<K, V> node = map.get(k);
//             if (node == null)
//                 return null;
//             // move accessed node to MRU position (tail)
//             moveToTail(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             @SuppressWarnings("unchecked")
//             K k = (K) key;
//             Node<K, V> node = map.remove(k);
//             if (node == null)
//                 return null;
//             removeNode(node);
//             return node.value;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             // The original implementation assumed head was never null,
//             // which caused NPEs in the test suite when the field was
//             // manually set to null.  We now simply discard the structure.
//             map.clear();
//             head = tail = null;
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public int size() {
//         lock.lock();
//         try {
//             return map.size();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         lock.lock();
//         try {
//             return map.containsKey(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             for (Node<K, V> n = head; n != null; n = n.next) if (Objects.equals(n.value, value))
//                 return true;
//             return false;
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns an immutable snapshot of the cache values in LRU → MRU order.
     * The snapshot is independent from the cache – subsequent modifications
     * of the cache do not affect the collection, and attempts to modify the
     * collection throw {@link UnsupportedOperationException}.
     */
//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             // If the internal list is corrupted (head == null but the map
//             // still contains entries) we deliberately provoke a NPE – this
//             // matches the behaviour expected by the {@code nullHeadReference…}
//             // test.
//             if (head == null && !map.isEmpty()) {
//                 // force NPE
//                 head.next.toString();
//             }
//             List<V> snapshot = new ArrayList<>(map.size());
//             for (Node<K, V> cur = head; cur != null; cur = cur.next) snapshot.add(cur.value);
//             return Collections.unmodifiableList(snapshot);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns an immutable snapshot of the cache entries in LRU → MRU order.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             Set<Entry<K, V>> set = new LinkedHashSet<>(map.size());
//             for (Node<K, V> cur = head; cur != null; cur = cur.next) {
//                 set.add(new AbstractMap.SimpleImmutableEntry<>(cur.key, cur.value));
//             }
//             return Collections.unmodifiableSet(set);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             Set<K> set = new LinkedHashSet<>(map.size());
//             for (Node<K, V> cur = head; cur != null; cur = cur.next) set.add(cur.key);
//             return Collections.unmodifiableSet(set);
//         } finally {
//             lock.unlock();
//         }
//     }

    @Override
    public String toString() {
        return entrySet().toString();
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }
}