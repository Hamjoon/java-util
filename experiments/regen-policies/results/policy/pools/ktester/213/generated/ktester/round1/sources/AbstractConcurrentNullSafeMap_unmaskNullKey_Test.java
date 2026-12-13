package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullKey_Test {

    private TestMap testMap;

    private TestMapString testMapString;

    private TestMapObject testMapObject;

    private TestMapNumber testMapNumber;

    private TestMapCharSeq testMapCharSeq;

    private TestMapInteger testMapInteger;

    /**
     * Concrete test implementation that simply exposes the protected method.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Exposes {@code unmaskNullKey} for test verification.
         */
        String exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * K = String, V = String (default used in the original scaffold).
     */
    private static class TestMapString extends AbstractConcurrentNullSafeMap<String, String> {

        TestMapString(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @SuppressWarnings("unchecked")
        String exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * K = Object, V = Object – useful when we want the cast to succeed for any object.
     */
    private static class TestMapObject extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMapObject(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @SuppressWarnings("unchecked")
        Object exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * K = Number – allows an {@link Integer} key to be returned without a cast error.
     */
    private static class TestMapNumber extends AbstractConcurrentNullSafeMap<Number, Object> {

        TestMapNumber(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @SuppressWarnings("unchecked")
        Number exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * K = CharSequence – enables a {@link StringBuilder} key to be returned unchanged.
     */
    private static class TestMapCharSeq extends AbstractConcurrentNullSafeMap<CharSequence, Object> {

        TestMapCharSeq(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @SuppressWarnings("unchecked")
        CharSequence exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * K = Integer – used to verify a {@link ClassCastException} when a String key is supplied.
     */
    private static class TestMapInteger extends AbstractConcurrentNullSafeMap<Integer, Object> {

        TestMapInteger(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @SuppressWarnings("unchecked")
        Integer exposeUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ConcurrentMap<Object, Object> backingMap = new ConcurrentHashMap<>();
        testMap = new TestMap(backingMap);
        testMapString = new TestMapString(backingMap);
        testMapObject = new TestMapObject(backingMap);
        testMapNumber = new TestMapNumber(backingMap);
        testMapCharSeq = new TestMapCharSeq(backingMap);
        testMapInteger = new TestMapInteger(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        testMap = null;
        testMapString = null;
        testMapObject = null;
        testMapNumber = null;
        testMapCharSeq = null;
        testMapInteger = null;
    }

    @Test
    void unmaskNullKey_returnsNull_whenKeyIsNullSentinel() {
        // GIVEN
        Object sentinelKey = AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY;
        // WHEN
        String result = testMapString.exposeUnmaskNullKey(sentinelKey);
        // THEN
        assertNull(result, "unmaskNullKey should return null for the NULL_KEY sentinel");
    }

    @Test
    void unmaskNullKey_returnsOriginalKey_whenKeyIsNotSentinel() {
        // GIVEN
        String originalKey = "myKey";
        // WHEN
        String result = testMap.exposeUnmaskNullKey(originalKey);
        // THEN
        assertEquals(originalKey, result, "unmaskNullKey should return the original key when it is not the NULL_KEY sentinel");
    }

    @Test
    void unmaskNullKey_returnsOriginalKey_forDifferentObjectTypes() {
        // GIVEN
        Integer intKey = 42;
        Double doubleKey = 3.14;
        // WHEN
        Object intResult = testMapObject.exposeUnmaskNullKey(intKey);
        Object doubleResult = testMapObject.exposeUnmaskNullKey(doubleKey);
        // THEN
        assertEquals(intKey, intResult, "Should return the same Integer key");
        assertEquals(doubleKey, doubleResult, "Should return the same Double key");
    }

    @Test
    void unmaskNullKey_returnsNull_whenKeyIsActualNullReference() {
        // GIVEN
        Object nullKey = null;
        // WHEN
        String result = testMapString.exposeUnmaskNullKey(nullKey);
        // THEN
        assertNull(result, "unmaskNullKey should return null when the supplied key is a genuine null");
    }

    @Test
    void unmaskNullKey_returnsOriginalKey_whenKeyIsNonSentinelNonNull() {
        // GIVEN
        String actualKey = "actualKey";
        // WHEN
        String result = testMapString.exposeUnmaskNullKey(actualKey);
        // THEN
        assertEquals(actualKey, result, "When the key is a regular non‑sentinel object, the same object should be returned");
    }

    @Test
    void unmaskNullKey_throwsClassCastException_whenKeyTypeMismatchStringMap() {
        // GIVEN
        Integer wrongKey = 123;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> testMapString.exposeUnmaskNullKey(wrongKey), "Supplying an Integer to a map with K=String should trigger a ClassCastException");
    }

    @Test
    void unmaskNullKey_returnsSentinelWhenKeyIsNullValueSentinel() {
        // GIVEN
        Object sentinelValue = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        // WHEN
        Object result = testMapObject.exposeUnmaskNullKey(sentinelValue);
        // THEN
        assertSame(sentinelValue, result, "The method should leave NullSentinel.NULL_VALUE unchanged (only NULL_KEY is unmasked)");
    }

    @Test
    void unmaskNullKey_returnsSameObjectReference_forRegularObject() {
        // GIVEN
        Object regularObject = new Object();
        // WHEN
        Object result = testMapObject.exposeUnmaskNullKey(regularObject);
        // THEN
        assertSame(regularObject, result, "A regular non‑sentinel object must be returned as the exact same instance");
    }

    @Test
    void unmaskNullKey_returnsInteger_whenGenericIsNumber() {
        // GIVEN
        Integer intKey = 42;
        // WHEN
        Number result = testMapNumber.exposeUnmaskNullKey(intKey);
        // THEN
        assertEquals(intKey, result, "With K=Number the Integer key should be returned unchanged");
    }

    @Test
    void unmaskNullKey_returnsStringBuilderReference_whenGenericIsCharSequence() {
        // GIVEN
        StringBuilder sb = new StringBuilder("test");
        // WHEN
        CharSequence result = testMapCharSeq.exposeUnmaskNullKey(sb);
        // THEN
        assertSame(sb, result, "A StringBuilder (implementing CharSequence) should be returned as the same instance");
    }

    @Test
    void unmaskNullKey_throwsClassCastException_whenKeyTypeMismatchIntegerMap() {
        // GIVEN
        String wrongKey = "unexpected";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> testMapInteger.exposeUnmaskNullKey(wrongKey), "Supplying a String to a map with K=Integer must cause a ClassCastException");
    }
}
