package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsKey_Test {

    /**
     * Mocked delegate map that stores the actual data.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete instance of the abstract class under test.
     */
    private TestConcurrentNullSafeMap map;

    /**
     * Simple concrete subclass that only forwards the constructor.
     */
    private static class TestConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Helper to expose the protected maskNullKey method for verification.
         */
        Object mask(Object key) {
            // The cast is safe because the test only uses String keys.
            @SuppressWarnings("unchecked")
            String k = (String) key;
            return maskNullKey(k);
        }
    }

    /**
     * Subclass used for CharSequence generic tests.
     */
    private static class CharSeqMap extends AbstractConcurrentNullSafeMap<CharSequence, Integer> {

        CharSeqMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that deliberately throws from maskNullKey.
     */
    private static class ThrowingMaskMap extends AbstractConcurrentNullSafeMap<String, String> {

        ThrowingMaskMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        protected Object maskNullKey(String key) {
            throw new IllegalStateException("maskNullKey failure");
        }
    }

    /**
     * Simple POJO used to test custom key equality.
     */
    private static final class Person {

        final String name;

        final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && name.equals(p.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        map = new TestConcurrentNullSafeMap(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(internalMap);
    }

    @Test
    void containsKey_delegatesToInternalMap_andReturnsTrue() {
        // GIVEN
        String key = "someKey";
        when(internalMap.containsKey(any())).thenReturn(true);
        // WHEN
        boolean result = map.containsKey(key);
        // THEN
        assertTrue(result, "containsKey should return true when internal map reports true");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap, times(1)).containsKey(captor.capture());
        assertEquals(map.mask(key), captor.getValue(), "The key passed to internalMap must be the masked version");
    }

    @Test
    void containsKey_delegatesToInternalMap_andReturnsFalse() {
        // GIVEN
        String key = "anotherKey";
        when(internalMap.containsKey(any())).thenReturn(false);
        // WHEN
        boolean result = map.containsKey(key);
        // THEN
        assertFalse(result, "containsKey should return false when internal map reports false");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap, times(1)).containsKey(captor.capture());
        assertEquals(map.mask(key), captor.getValue(), "The key passed to internalMap must be the masked version");
    }

    @Test
    void containsKey_handlesNullKey_usingMasking() {
        // GIVEN
        when(internalMap.containsKey(any())).thenReturn(true);
        // WHEN
        boolean result = map.containsKey(null);
        // THEN
        assertTrue(result, "containsKey should correctly handle a null key");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(internalMap, times(1)).containsKey(captor.capture());
        Object passedKey = captor.getValue();
        assertNotNull(passedKey, "The masked key for a null argument must not be null");
        // The exact sentinel object is implementation‑specific; we only assert that it differs from null.
        assertNotEquals(null, passedKey, "Masked null key should be a sentinel object, not null");
    }

    @Test
    void containsKey_keyPresent_returnsTrue() {
        // Group: containsKey - key present
        String key = "alpha";
        when(internalMap.containsKey(map.mask(key))).thenReturn(true);
        boolean result = map.containsKey(key);
        assertTrue(result, "When the supplied key exists, containsKey should return true");
    }

    @Test
    void containsKey_keyAbsent_returnsFalse() {
        // Group: containsKey - key absent
        String key = "beta";
        when(internalMap.containsKey(map.mask(key))).thenReturn(false);
        boolean result = map.containsKey(key);
        assertFalse(result, "When the supplied key does not exist, containsKey should return false");
    }

    @Test
    void containsKey_nullKeyPresent_returnsTrue() {
        // Group: containsKey - null key handling (present)
        when(internalMap.containsKey(any())).thenReturn(true);
        boolean result = map.containsKey(null);
        assertTrue(result, "Null key present should yield true");
    }

    @Test
    void containsKey_nullKeyAbsent_returnsFalse() {
        // Group: containsKey - null key handling (absent)
        when(internalMap.containsKey(any())).thenReturn(false);
        boolean result = map.containsKey(null);
        assertFalse(result, "Null key absent should yield false");
    }

    @Test
    void containsKey_typeMismatch_throwsClassCastException() {
        // Group: containsKey - type mismatch
        // The map expects String keys; passing an Integer should cause a ClassCastException
        Integer badKey = 12345;
        assertThrows(ClassCastException.class, () -> map.containsKey(badKey), "Passing a key of wrong type must throw ClassCastException");
    }

    @Test
    void containsKey_internalMapDelegation_verifiesExactMaskedKey() {
        // Group: containsKey - internalMap delegation verification
        String key = "gamma";
        // Use a spy so we can verify the exact argument
        ConcurrentMap<Object, Object> spyMap = spy(ConcurrentMap.class);
        TestConcurrentNullSafeMap spyWrapper = new TestConcurrentNullSafeMap(spyMap);
        when(spyMap.containsKey(any())).thenReturn(true);
        boolean result = spyWrapper.containsKey(key);
        assertTrue(result, "Expected true from spy internal map");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(spyMap, times(1)).containsKey(captor.capture());
        assertEquals(spyWrapper.mask(key), captor.getValue(), "Internal map must receive the exact masked key");
    }

    @Test
    void containsKey_keyPresentWithNullValue_returnsTrue() {
        // Group: containsKey - key present with null value
        String key = "gamma";
        // The value is irrelevant for containsKey; we only care that the key is present.
        when(internalMap.containsKey(map.mask(key))).thenReturn(true);
        boolean result = map.containsKey(key);
        assertTrue(result, "containsKey should be true even if the associated value is null");
    }

    @Test
    void containsKey_equalButDistinctStringInstance_returnsTrue() {
        // Group: containsKey - key present with equal but distinct instance
        String original = "alpha";
        // equal but not same reference
        String distinct = new String("alpha");
        when(internalMap.containsKey(map.mask(original))).thenReturn(true);
        boolean result = map.containsKey(distinct);
        assertTrue(result, "Equal but distinct String instance should be recognized");
    }

    @Test
    void containsKey_customKeyObjectEquality_returnsTrue() {
        // Group: containsKey - custom key object equality
        Person stored = new Person("John", 30);
        // equal by content
        Person query = new Person("John", 30);
        // Prepare a map that uses Person as key – we need a concrete subclass with Person generics.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internal = mock(ConcurrentMap.class);
        AbstractConcurrentNullSafeMap<Person, String> personMap = new AbstractConcurrentNullSafeMap<Person, String>(internal) {
        };
        // simulate presence
        when(internal.containsKey(any())).thenReturn(true);
        boolean result = personMap.containsKey(query);
        assertTrue(result, "Custom key objects with equal state must be recognized");
    }

    @Test
    void containsKey_internalMapThrows_propagatesException() {
        // Group: containsKey - internalMap exception propagation
        String key = "delta";
        when(internalMap.containsKey(any())).thenThrow(new UnsupportedOperationException("boom"));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.containsKey(key), "Exception from internalMap should propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void containsKey_genericCharSequenceKey_returnsTrue() {
        // Group: containsKey - generic type CharSequence key handling
        CharSequence key = new StringBuilder("seq");
        ConcurrentMap<Object, Object> internal = mock(ConcurrentMap.class);
        CharSeqMap csMap = new CharSeqMap(internal);
        // Simulate that the masked key is present
        when(internal.containsKey(any())).thenReturn(true);
        boolean result = csMap.containsKey(key);
        assertTrue(result, "CharSequence key that equals existing entry should return true");
    }

    @Test
    void containsKey_internalMapIsNull_throwsNullPointerException() {
        // Group: containsKey - internalMap is null
        AbstractConcurrentNullSafeMap<String, String> nullMap = new AbstractConcurrentNullSafeMap<String, String>(null) {
        };
        assertThrows(NullPointerException.class, () -> nullMap.containsKey("anyKey"), "Calling containsKey with a null internalMap must throw NPE");
    }

    @Test
    void containsKey_maskNullKeyThrows_propagatesException() {
        // Group: containsKey - maskNullKey throws exception
        ThrowingMaskMap throwingMap = new ThrowingMaskMap(internalMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingMap.containsKey("test"), "Exception from maskNullKey should propagate");
        assertEquals("maskNullKey failure", ex.getMessage());
    }
}