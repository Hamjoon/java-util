import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import java.lang.reflect.Field;
// import com.cedarsoftware.util.AbstractConcurrentNullSafeMap.NullSentinel;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullValue_Test {

    /**
     * Mocked backing map – not used by the tests for {@code unmaskNullValue} but required by the constructor.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance of the test subclass.
     */
    private TestMap testMap;

    private StringMap stringMap;

    private NumberMap numberMap;

    private ObjectMap objectMap;

    private StringArrayMap stringArrayMap;

    private LongMap longMap;

    private ListMap listMap;

    /**
     * Sentinel representing a {@code null} value.
     */
    private static final Object NULL_VALUE_SENTINEL;

    /**
     * Sentinel representing a {@code null} key.
     */
    private static final Object NULL_KEY_SENTINEL;

    /**
     * A concrete implementation used only for testing the protected method.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Exposes the protected {@code unmaskNullValue} for testing.
         */
        @Override
        public String unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = String
     */
    private static class StringMap extends AbstractConcurrentNullSafeMap<String, String> {

        StringMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public String unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = Number
     */
    private static class NumberMap extends AbstractConcurrentNullSafeMap<String, Number> {

        NumberMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public Number unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = Object
     */
    private static class ObjectMap extends AbstractConcurrentNullSafeMap<String, Object> {

        ObjectMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public Object unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = String[] (array of String)
     */
    private static class StringArrayMap extends AbstractConcurrentNullSafeMap<String, String[]> {

        StringArrayMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public String[] unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = Long
     */
    private static class LongMap extends AbstractConcurrentNullSafeMap<String, Long> {

        LongMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public Long unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * V = List<?>
     */
    private static class ListMap extends AbstractConcurrentNullSafeMap<String, List<?>> {

        ListMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        public List<?> unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
    }

    /**
     * Simple user‑defined type used in one of the tests.
     */
    class MyValue {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete maps with the mocked backing map.
        testMap = new TestMap(mockInternalMap);
        stringMap = new StringMap(mockInternalMap);
        numberMap = new NumberMap(mockInternalMap);
        objectMap = new ObjectMap(mockInternalMap);
        stringArrayMap = new StringArrayMap(mockInternalMap);
        longMap = new LongMap(mockInternalMap);
        listMap = new ListMap(mockInternalMap);
    }

    @Test
    @DisplayName("unmaskNullValue returns null when the sentinel for null value is supplied")
    void unmaskNullValueReturnsNullForSentinel() {
        // GIVEN
        Object sentinel = NULL_VALUE_SENTINEL;
        // WHEN
        String result = testMap.unmaskNullValue(sentinel);
        // THEN
        assertNull(result, "The method should convert the NULL_VALUE sentinel back to null");
    }

    @Test
    @DisplayName("unmaskNullValue returns the original value when it is not the sentinel")
    void unmaskNullValueReturnsOriginalWhenNotSentinel() {
        // GIVEN
        String original = "actualValue";
        // WHEN
        String result = testMap.unmaskNullValue(original);
        // THEN
        assertSame(original, result, "The method should return the supplied non‑sentinel value unchanged");
    }

    @Test
    @DisplayName("unmaskNullValue gracefully handles a literal null argument")
    void unmaskNullValueHandlesLiteralNull() {
        // GIVEN
        Object literalNull = null;
        // WHEN
        String result = testMap.unmaskNullValue(literalNull);
        // THEN
        assertNull(result, "A literal null should be propagated as null (no sentinel involved)");
    }

    @Test
    @DisplayName("NULL_KEY sentinel is returned unchanged when V = Object")
    void nullKeySentinelReturnedUnchangedForObjectV() {
        Object sentinel = NULL_KEY_SENTINEL;
        Object result = objectMap.unmaskNullValue(sentinel);
        assertSame(sentinel, result, "NULL_KEY sentinel should be returned unchanged for V=Object");
    }

    @Test
    @DisplayName("NULL_KEY sentinel causes ClassCastException when V = String")
    void nullKeySentinelCausesClassCastForStringV() {
        Object sentinel = NULL_KEY_SENTINEL;
        assertThrows(ClassCastException.class, () -> stringMap.unmaskNullValue(sentinel), "Casting NULL_KEY sentinel to String should throw ClassCastException");
    }

    @Test
    @DisplayName("Integer value is assignable to V = Number and returned unchanged")
    void integerAssignableToNumberV() {
        Integer value = 42;
        Number result = numberMap.unmaskNullValue(value);
        assertSame(value, result, "Integer should be returned unchanged when V is Number");
    }

    @Test
    @DisplayName("Arbitrary user‑defined object is returned unchanged for V = Object")
    void arbitraryObjectReturnedUnchangedForObjectV() {
        MyValue myValue = new MyValue();
        Object result = objectMap.unmaskNullValue(myValue);
        assertSame(myValue, result, "Custom object should be returned unchanged for V=Object");
    }

    @Test
    @DisplayName("Array value is returned unchanged for V = Object")
    void arrayReturnedUnchangedForObjectV() {
        int[] array = new int[] { 1, 2, 3 };
        Object result = objectMap.unmaskNullValue(array);
        assertSame(array, result, "Array should be returned unchanged for V=Object");
    }

    @Test
    @DisplayName("ClassCastException when V = String[] and an int[] is supplied")
    void intArrayCausesClassCastForStringArrayV() {
        int[] intArray = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> stringArrayMap.unmaskNullValue(intArray), "int[] cannot be cast to String[] – should throw ClassCastException");
    }

    @Test
    @DisplayName("ClassCastException when V = Long and an Integer is supplied")
    void integerCausesClassCastForLongV() {
        Integer value = 42;
        assertThrows(ClassCastException.class, () -> longMap.unmaskNullValue(value), "Integer cannot be cast to Long – should throw ClassCastException");
    }

    @Test
    @DisplayName("ClassCastException when V = List<?> and a String is supplied")
    void stringCausesClassCastForListV() {
        String notAList = "not a list";
        assertThrows(ClassCastException.class, () -> listMap.unmaskNullValue(notAList), "String cannot be cast to List – should throw ClassCastException");
    }

    @Test
    @DisplayName("ClassCastException when V = String and an Integer is supplied")
    void integerCausesClassCastForStringV() {
        Integer value = 123;
        assertThrows(ClassCastException.class, () -> stringMap.unmaskNullValue(value), "Integer cannot be cast to String – should throw ClassCastException");
    }
}