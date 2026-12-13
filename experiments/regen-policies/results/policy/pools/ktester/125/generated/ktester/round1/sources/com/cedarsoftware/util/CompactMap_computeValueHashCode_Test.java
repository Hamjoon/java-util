import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeValueHashCode_Test {

//     private TestMap map;

    class CustomObject {

        @Override
        public int hashCode() {
            return 123456;
        }
    }

    class NegativeHashObject {

        @Override
        public int hashCode() {
            return -999;
        }
    }

    class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return id * 31;
        }
    }

    /* ---------------------------------------------------------------------- */
//     class CustomObject {

        @Override
        public int hashCode() {
            return 123456;
        }
    }

//     class NegativeHashObject {

        @Override
        public int hashCode() {
            return -999;
        }
    }

//     class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return id * 31;
        }
    }

    /**
     * Simple concrete subclass that makes the protected method public for testing.
     */
//     private static class TestMap extends CompactMap<Object, Object> {

//         @Override
//         protected int compactSize() {
//             // minimal size for the compact array
//             return 3;
//         }

//         @Override
//         protected Map<Object, Object> getNewMap() {
//             return new HashMap<>();
//         }

        /**
         * Expose the protected method so the test can call it directly.
         */
//         public int computeValueHashCodePublic(Object value) {
//             return super.computeValueHashCode(value);
//         }
    }

    /**
     * Object whose {@code hashCode()} throws a {@code RuntimeException}.
     */
    private static class ThrowingHashObject {

        @Override
        public int hashCode() {
            throw new RuntimeException("Intentional failure");
        }
    }

    /**
     * Object whose {@code hashCode()} throws an {@code AssertionError}.
     */
    private static class ErrorHashObject {

        @Override
        public int hashCode() {
            throw new AssertionError("Intentional error");
        }
    }

//     class CustomObject {

        @Override
        public int hashCode() {
            return 123456;
        }
    }

//     class NegativeHashObject {

        @Override
        public int hashCode() {
            return -999;
        }
    }

//     class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return id * 31;
        }
    }

    /**
     * Helper classes used by some tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

//     private static Stream<Arguments> valueProvider() {
//         Integer int42 = Integer.valueOf(42);
//         class CustomObject {
// 
//             @Override
//             public int hashCode() {
//                 return 123456;
//             }
//         }
//         CustomObject custom123456 = new CustomObject();
//         class NegativeHashObject {
// 
//             @Override
//             public int hashCode() {
//                 return -999;
//             }
//         }
//         NegativeHashObject negativeHash = new NegativeHashObject();
//         Boolean boolTrue = Boolean.TRUE;
//         CompactMap<Object, Object> otherMap = new CompactMap<Object, Object>() {
// 
//             @Override
//             protected int compactSize() {
//                 return 3;
//             }
// 
//             @Override
//             protected Map<Object, Object> getNewMap() {
//                 return new HashMap<>();
//             }
//         };
//         return Stream.of(Arguments.of(int42, int42.hashCode(), "Integer 42 should return its own hashCode (42)"), Arguments.of(custom123456, 123456, "Custom object must forward its overridden hashCode (123456)"), Arguments.of(negativeHash, -999, "Custom object with negative hash must return -999"), Arguments.of(boolTrue, 1231, "Boolean.TRUE has deterministic hashCode 1231"), Arguments.of(otherMap, otherMap.hashCode(), "A different CompactMap instance should return its own hashCode, not the special 17"));
//     }

    @Test
    void returnsSpecialHashWhenValueIsMapItself() {
        int hash = map.computeValueHashCodePublic(map);
        assertEquals(17, hash, "When the value equals the map instance the method must return 17");
    }

    @Test
    void returnsZeroWhenValueIsNull() {
        int hash = map.computeValueHashCodePublic(null);
        assertEquals(0, hash, "Null values must produce a hash code of 0");
    }

    @Test
    void returnsValueHashCodeForOrdinaryObject() {
        String value = "someString";
        int expected = value.hashCode();
        int actual = map.computeValueHashCodePublic(value);
        assertEquals(expected, actual, "The hash code should be delegated to the value's hashCode()");
    }

    @Test
    void returnsValueHashCodeForObjectWithCustomHashCode() {
        class Dummy {

            private final int id;

            Dummy(int id) {
                this.id = id;
            }

            @Override
            public int hashCode() {
                return id * 31;
            }
        }
        Dummy dummy = new Dummy(7);
        int expected = dummy.hashCode();
        int actual = map.computeValueHashCodePublic(dummy);
        assertEquals(expected, actual, "Custom hashCode implementation must be used");
    }

    @Test
    void doesNotReturnSpecialHashForDifferentInstanceEvenIfEqual() {
        Integer a = Integer.valueOf(42);
        Integer b = Integer.valueOf(42);
        assertNotSame(a, b);
        assertEquals(a, b);
        int hash = map.computeValueHashCodePublic(b);
        assertEquals(a.hashCode(), hash, "Equal objects must yield the same hash as their hashCode()");
        assertNotEquals(17, hash, "Only the exact map instance should trigger the special 17 value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("valueProvider")
    void returnsExpectedHashForVariousValues(Object input, int expectedHash, String description) {
        int actual = map.computeValueHashCodePublic(input);
        assertEquals(expectedHash, actual, () -> "Failed for input [" + input + "]: " + description);
    }

    @Test
    void propagatesRuntimeExceptionFromHashCode() {
        ThrowingHashObject obj = new ThrowingHashObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.computeValueHashCodePublic(obj), "RuntimeException from value.hashCode() must propagate unchanged");
        assertEquals("Intentional failure", ex.getMessage());
    }

    @Test
    void propagatesErrorFromHashCode() {
        ErrorHashObject obj = new ErrorHashObject();
        AssertionError err = assertThrows(AssertionError.class, () -> map.computeValueHashCodePublic(obj), "Error from value.hashCode() must propagate unchanged");
        assertEquals("Intentional error", err.getMessage());
    }
}