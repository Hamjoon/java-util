package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_2_Test {

    @Mock
    private ConcurrentMap<Object, Object> // mocked dependency
    internalMap;

    // system under test
    private TestMap testMap;

    /**
     * Concrete subclass that bypasses the null‑masking logic for simplicity.
     * It is generic so it can be reused with different key/value types in tests.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullKey(K key) {
            // identity – no special sentinel handling
            return key;
        }

        @Override
        protected Object maskNullValue(V value) {
            // identity – no special sentinel handling
            return value;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected V unmaskNullValue(Object value) {
            // identity cast
            return (V) value;
        }
    }

    /**
     * Subclass that throws IllegalArgumentException when a null key is masked
     */
    private static class ThrowingMaskKeyMap extends TestMap<String, String> {

        ThrowingMaskKeyMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullKey(String key) {
            if (key == null) {
                throw new IllegalArgumentException("null keys are not allowed");
            }
            return super.maskNullKey(key);
        }
    }

    /**
     * Subclass that throws IllegalArgumentException when a null value is masked
     */
    private static class ThrowingMaskValueMap extends TestMap<String, String> {

        ThrowingMaskValueMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullValue(String value) {
            if (value == null) {
                throw new IllegalArgumentException("null values are not allowed");
            }
            return super.maskNullValue(value);
        }
    }

    /**
     * Subclass whose unmaskNullValue throws IllegalStateException for a sentinel
     */
    private static class ThrowingUnmaskMap extends TestMap<String, String> {

        private static final Object SENTINEL = new Object();

        ThrowingUnmaskMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected String unmaskNullValue(Object value) {
            if (value == SENTINEL) {
                throw new IllegalStateException("Unexpected sentinel value");
            }
            return super.unmaskNullValue(value);
        }

        Object getSentinel() {
            return SENTINEL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test
        testMap = new TestMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Mockito mocks are automatically reset between tests by the extension,
        // but we clear any stubbing just to be explicit.
        clearInvocations(internalMap);
    }

//     @Test
//     void replace_ShouldDelegateToInternalMap_AndReturnPreviousValue() {
//         // given
//         String key = "key1";
//         String newValue = "newValue";
//         String previousValue = "oldValue";
//         when(internalMap.replace(key, newValue)).thenReturn(previousValue);
//         // when
//         String result = testMap.replace(key, newValue);
//         // then
//         assertEquals(previousValue, result, "replace should return the value previously associated with the key");
//         verify(internalMap, times(1)).replace(key, newValue);
//     }

//     @Test
//     void replace_WithNullKeyAndNullValue_ShouldDelegateAndReturnNull() {
//         // given
//         String key = null;
//         String newValue = null;
//         when(internalMap.replace(null, null)).thenReturn(null);
//         // when
//         String result = testMap.replace(key, newValue);
//         // then
//         assertNull(result, "replace should return null when the internal map returns null");
//         verify(internalMap, times(1)).replace(null, null);
//     }

//     @Test
//     void replace_WhenInternalMapReturnsNull_ShouldReturnNull() {
//         // given
//         String key = "someKey";
//         String newValue = "someValue";
//         when(internalMap.replace(key, newValue)).thenReturn(null);
//         // when
//         String result = testMap.replace(key, newValue);
//         // then
//         assertNull(result, "replace should propagate a null return from the internal map");
//         verify(internalMap, times(1)).replace(key, newValue);
//     }

//     @Test
//     void replace_KeyAlpha_ExistingValue_ReturnsOldValue() {
//         // key "alpha" exists with "oldValue"
//         when(internalMap.replace("alpha", "newValue")).thenReturn("oldValue");
//         String result = testMap.replace("alpha", "newValue");
//         assertEquals("oldValue", result);
//         verify(internalMap).replace("alpha", "newValue");
//     }

//     @Test
//     void replace_KeyBeta_ReplaceWithNull_ReturnsPreviousNonNull() {
//         // key "beta" exists with "previousBeta"
//         when(internalMap.replace("beta", null)).thenReturn("previousBeta");
//         String result = testMap.replace("beta", null);
//         assertEquals("previousBeta", result);
//         verify(internalMap).replace("beta", null);
//     }

//     @Test
//     void replace_NullKey_NoPriorMapping_ReturnsNull() {
//         // internal map returns null for null key
//         when(internalMap.replace(null, "someValue")).thenReturn(null);
//         String result = testMap.replace(null, "someValue");
//         assertNull(result);
//         verify(internalMap).replace(null, "someValue");
//     }

//     @Test
//     void replace_NullKeyAndNullValue_NoPriorMapping_ReturnsNull() {
//         when(internalMap.replace(null, null)).thenReturn(null);
//         String result = testMap.replace(null, null);
//         assertNull(result);
//         verify(internalMap).replace(null, null);
//     }

//     @Test
//     void replace_KeyGamma_NotPresent_ReturnsNullAndDoesNotAdd() {
//         when(internalMap.replace("gamma", "gammaNew")).thenReturn(null);
//         String result = testMap.replace("gamma", "gammaNew");
//         assertNull(result);
//         verify(internalMap).replace("gamma", "gammaNew");
//     }

//     @Test
//     void replace_KeyDelta_ExistingValue_ReturnsOldAndUpdates() {
//         when(internalMap.replace("delta", "deltaNew")).thenReturn("deltaOld");
//         String result = testMap.replace("delta", "deltaNew");
//         assertEquals("deltaOld", result);
//         verify(internalMap).replace("delta", "deltaNew");
//     }

//     @Test
//     void replace_KeyEpsilon_SameValue_ReturnsSame() {
//         when(internalMap.replace("epsilon", "same")).thenReturn("same");
//         String result = testMap.replace("epsilon", "same");
//         assertEquals("same", result);
//         verify(internalMap).replace("epsilon", "same");
//     }

//     @Test
//     void replace_KeyZeta_NullPrevValue_ReturnsNull() {
//         // key "zeta" present with a null value (internal map would have stored a sentinel)
//         when(internalMap.replace("zeta", "newZ")).thenReturn(null);
//         String result = testMap.replace("zeta", "newZ");
//         assertNull(result);
//         verify(internalMap).replace("zeta", "newZ");
//     }

//     @Test
//     void replace_KeyEta_NullToNull_ReturnsNull() {
//         when(internalMap.replace("eta", null)).thenReturn(null);
//         String result = testMap.replace("eta", null);
//         assertNull(result);
//         verify(internalMap).replace("eta", null);
//     }

    @Test
    void replace_IntegerKey_NotPresent_ReturnsNull() {
        // Using an Integer key; our generic TestMap can handle it.
        when(internalMap.replace(123, "intKeyValue")).thenReturn(null);
        TestMap<Integer, String> intMap = new TestMap<>(internalMap);
        String result = intMap.replace(123, "intKeyValue");
        assertNull(result);
        verify(internalMap).replace(123, "intKeyValue");
    }

//     @Test
//     void replace_NullKey_ExistingValue_ReturnsOldAndUpdates() {
//         when(internalMap.replace(null, "newNullValue")).thenReturn("oldNullValue");
//         String result = testMap.replace(null, "newNullValue");
//         assertEquals("oldNullValue", result);
//         verify(internalMap).replace(null, "newNullValue");
//     }

//     @Test
//     void replace_NullKey_WithNullValue_ExistingValue_ReturnsOld() {
//         when(internalMap.replace(null, null)).thenReturn("oldNullValue");
//         String result = testMap.replace(null, null);
//         assertEquals("oldNullValue", result);
//         verify(internalMap).replace(null, null);
//     }

    @Test
    void replace_WithNullInternalMap_ShouldThrowNullPointerException() {
        TestMap<String, String> mapWithNullInternal = new TestMap<>(null);
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.replace("anyKey", "anyValue"), "Calling replace when internalMap is null must throw NPE");
    }

    @Test
    void replace_InternalMapThrowsUnsupportedOperationException_Propagates() {
        when(internalMap.replace("key1", "val1")).thenThrow(new UnsupportedOperationException("not supported"));
        assertThrows(UnsupportedOperationException.class, () -> testMap.replace("key1", "val1"), "UnsupportedOperationException should propagate unchanged");
    }

    @Test
    void replace_InternalMapThrowsClassCastException_Propagates() {
        when(internalMap.replace(12345, "stringValue")).thenThrow(new ClassCastException("bad key type"));
        TestMap<Integer, String> map = new TestMap<>(internalMap);
        assertThrows(ClassCastException.class, () -> map.replace(12345, "stringValue"), "ClassCastException should bubble up from internalMap.replace");
    }

    @Test
    void replace_MaskNullKeyThrowsIllegalArgumentException_Propagates() {
        ThrowingMaskKeyMap map = new ThrowingMaskKeyMap(internalMap);
        assertThrows(IllegalArgumentException.class, () -> map.replace(null, "valid"), "Exception from maskNullKey should propagate");
    }

    @Test
    void replace_MaskNullValueThrowsIllegalArgumentException_Propagates() {
        ThrowingMaskValueMap map = new ThrowingMaskValueMap(internalMap);
        assertThrows(IllegalArgumentException.class, () -> map.replace("validKey", null), "Exception from maskNullValue should propagate");
    }

    @Test
    void replace_UnmaskThrowsIllegalStateException_Propagates() {
        ThrowingUnmaskMap map = new ThrowingUnmaskMap(internalMap);
        Object sentinel = map.getSentinel();
        // internalMap returns the sentinel that will cause unmask to fail
        when(internalMap.replace("validKey", "validValue")).thenReturn(sentinel);
        assertThrows(IllegalStateException.class, () -> map.replace("validKey", "validValue"), "Exception from unmaskNullValue should propagate");
    }
}