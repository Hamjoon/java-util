import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;

class LockingLRUCacheStrategy_get_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Helper subclass that can invoke the private {@code moveToHead} method via reflection.
     */
    class TestCache extends LockingLRUCacheStrategy<String, String> {

        TestCache(int capacity) {
            super(capacity);
        }

        /**
         * Calls the private {@code moveToHead(Node)} method using reflection.
         */
        void invokeMoveToHead(Object node) throws Exception {
            // The private inner class is named LockingLRUCacheStrategy$Node
            Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
            Method m = LockingLRUCacheStrategy.class.getDeclaredMethod("moveToHead", nodeClass);
            m.setAccessible(true);
            m.invoke(this, node);
        }
    }

    /**
     * Cache that throws an exception after acquiring the internal lock.
     */
    class ExceptionThrowingCache extends LockingLRUCacheStrategy<String, String> {

        ExceptionThrowingCache(int capacity) {
            super(capacity);
        }

        @Override
        public String get(Object key) {
            try {
                // Access the private {@code lock} field via reflection.
                Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
                lockField.setAccessible(true);
                Lock lock = (Lock) lockField.get(this);
                if (lock.tryLock()) {
                    try {
                        throw new RuntimeException("moveToHead failure");
                    } finally {
                        lock.unlock();
                    }
                }
                return null;
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Create a fresh cache for each test. The capacity is deliberately small so we can
     * also verify that the cache still behaves correctly when it is not full.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity 3 is enough for the tests that need a non‑full cache
        cache = new LockingLRUCacheStrategy<>(3);
//         cache.put("presentKey", "value1");
//         cache.put("firstKey", "valueFirst");
//         cache.put("secondKey", "valueSecond");
//         cache.put("keyWithNullValue", null);
        // allow null key/value for relevant tests
        cache.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /* --------------------------------------------------------------------- */
    private static void setFinalField(Object target, String fieldName, Object newValue) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            // remove final modifier
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(f, f.getModifiers() & (~Modifier.FINAL));
            f.set(target, newValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> missingKeyProvider() {
        return Stream.of(Arguments.of("missingKey"));
    }

    @Test
    void get_ReturnsValue_WhenKeyIsPresent() {
        String value = cache.get("presentKey");
        assertEquals("value1", value, "The value returned by get() should match the stored value");
    }

    @Test
    void get_ReturnsNull_WhenKeyIsAbsent() {
        String value = cache.get("missingKey");
        assertNull(value, "Getting a non‑existent key should return null");
    }

    @Test
    void get_AllowsNullKeyAndNullValue() {
        cache.put(null, null);
        String value = cache.get(null);
        assertNull(value, "A null key that maps to a null value should be retrieved as null");
    }

    @Test
    void get_DoesNotThrowWhenCacheIsEmpty() {
        cache.clear();
        assertDoesNotThrow(() -> {
            String value = cache.get("anyKey");
            assertNull(value, "Getting from an empty cache should return null");
        });
    }

    @Test
    void get_ConcurrentAccessDoesNotBlock() {
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                cache.get("firstKey");
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                cache.get("secondKey");
            }
        });
        t1.start();
        t2.start();
        try {
            t1.join(2000);
            t2.join(2000);
            assertFalse(t1.isAlive(), "Thread 1 should have finished without deadlock");
            assertFalse(t2.isAlive(), "Thread 2 should have finished without deadlock");
        } catch (InterruptedException e) {
            fail("Test interrupted while waiting for threads to finish", e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_KeyNotPresent_ReturnsNullWithoutLocking() {
        Lock lockSpy = spy(new ReentrantLock());
        setFinalField(cache, "lock", lockSpy);
        String result = cache.get("missingKey");
        assertNull(result, "When the key is absent, get() should return null");
        verify(lockSpy, never()).tryLock();
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void get_KeyPresent_LockFree_MovesToHeadAndReturnsValue() throws Exception {
//         Lock lockMock = mock(Lock.class);
//         when(lockMock.tryLock()).thenReturn(true);
//         doNothing().when(lockMock).unlock();
//         setFinalField(cache, "lock", lockMock);
//         // Spy the cache to verify interaction with the lock
//         LockingLRUCacheStrategy<String, String> cacheSpy = spy(cache);
//         String value = cacheSpy.get("presentKey");
//         assertEquals("value1", value, "Returned value must match the stored one");
//         verify(lockMock, times(1)).tryLock();
//         verify(lockMock, times(1)).unlock();
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void get_KeyPresent_LockHeld_TryLockFails_ReturnsValueWithoutMoving() throws Exception {
        Lock lockMock = mock(Lock.class);
        when(lockMock.tryLock()).thenReturn(false);
        setFinalField(cache, "lock", lockMock);
        String value = cache.get("presentKey");
        assertEquals("value1", value, "Even when lock is held, get() must return the stored value");
        verify(lockMock, times(1)).tryLock();
        verify(lockMock, never()).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_NullKeyNotPresent_ReturnsNull() {
        cache.remove(null);
        String result = cache.get(null);
        assertNull(result, "Null key that is absent should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_NullKeyPresentWithNullValue_ReturnsNullAndAttemptsLock() throws Exception {
        Lock lockMock = mock(Lock.class);
        when(lockMock.tryLock()).thenReturn(true);
        doNothing().when(lockMock).unlock();
        setFinalField(cache, "lock", lockMock);
        String result = cache.get(null);
        assertNull(result, "Null key mapping to null value should return null");
        verify(lockMock, times(1)).tryLock();
        verify(lockMock, times(1)).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_KeyPresentWithNullValue_ReturnsNull() {
        String result = cache.get("keyWithNullValue");
        assertNull(result, "Key with a stored null value must return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_WrongTypeKey_ReturnsNull() {
        Object result = cache.get(12345);
        assertNull(result, "A key of incompatible type should result in null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_KeyPresent_LockFree_VerifyMoveToHeadSideEffect() {
        String first = cache.get("firstKey");
        assertEquals("valueFirst", first);
        // Accessing another key should still succeed, confirming that the cache remains functional.
        String second = cache.get("secondKey");
        assertEquals("valueSecond", second);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_CacheThrowsRuntimeException_Propagates() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> cacheMock = mock(ConcurrentHashMapNullSafe.class);
        when(cacheMock.get(any())).thenThrow(new RuntimeException("boom"));
        setFinalField(cache, "cache", cacheMock);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.get("anyKey"), "Exception from internal cache should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_LockTryLockThrowsRuntimeException_Propagates() throws Exception {
        Lock lockMock = mock(Lock.class);
        when(lockMock.tryLock()).thenThrow(new RuntimeException("lock failure"));
        setFinalField(cache, "lock", lockMock);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.get("presentKey"), "Exception from tryLock should propagate");
        assertEquals("lock failure", ex.getMessage());
        verify(lockMock, never()).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_MoveToHeadThrowsRuntimeException_UnlockIsStillCalled() throws Exception {
        ExceptionThrowingCache excCache = new ExceptionThrowingCache(3);
        excCache.put("presentKey", "value1");
        Lock lockMock = mock(Lock.class);
        when(lockMock.tryLock()).thenReturn(true);
        doNothing().when(lockMock).unlock();
        setFinalField(excCache, "lock", lockMock);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> excCache.get("presentKey"), "Exception from moveToHead (simulated) should propagate");
        assertEquals("moveToHead failure", ex.getMessage());
        verify(lockMock, times(1)).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void get_NullKey_NullPointerExceptionFromCache_Propagates() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> cacheMock = mock(ConcurrentHashMapNullSafe.class);
        when(cacheMock.get(isNull())).thenThrow(new NullPointerException("null key not allowed"));
        setFinalField(cache, "cache", cacheMock);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> cache.get(null), "NullPointerException from the underlying cache should propagate");
        assertEquals("null key not allowed", ex.getMessage());
    }

    // Example of a parameterized test for the "key not present" group
    @ParameterizedTest
    @MethodSource("missingKeyProvider")
    void get_Parameterized_KeyNotPresent(String key) {
        assertNull(cache.get(key), "Parameterized test: key not present should return null");
    }
}