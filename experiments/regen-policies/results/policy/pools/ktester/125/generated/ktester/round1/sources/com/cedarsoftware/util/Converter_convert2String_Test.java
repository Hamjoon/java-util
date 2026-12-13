import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.MalformedInputException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convert2String_Test {

    class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

    class TestPojo {

        private final String name = "Alice";

        private final int age = 30;

        @Override
        public String toString() {
            return "TestPojo{name='Alice', age=30}";
        }
    }

    class BrokenPojo {

        @Override
        public String toString() {
            throw new IllegalStateException("broken toString");
        }
    }

    /* ---------------------------------------------------------------------- */
//     class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

//     class TestPojo {

        private final String name = "Alice";

        private final int age = 30;

        @Override
        public String toString() {
            return "TestPojo{name='Alice', age=30}";
        }
    }

//     class BrokenPojo {

        @Override
        public String toString() {
            throw new IllegalStateException("broken toString");
        }
    }

//     class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

//     class TestPojo {

        private final String name = "Alice";

        private final int age = 30;

        @Override
        public String toString() {
            return "TestPojo{name='Alice', age=30}";
        }
    }

//     class BrokenPojo {

        @Override
        public String toString() {
            throw new IllegalStateException("broken toString");
        }
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of("String unchanged", "Hello World", "Hello World"), Arguments.of("Positive Integer", 42, "42"), Arguments.of("Negative Integer", -7, "-7"), Arguments.of("Double conversion", 3.14159, "3.14159"), Arguments.of("Boolean true", true, "true"), Arguments.of("Boolean false", false, "false"), Arguments.of("Character conversion", 'c', "c"));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of("BigInteger conversion", new BigInteger("12345678901234567890"), "12345678901234567890"), Arguments.of("BigDecimal conversion", new BigDecimal("12345.6789"), "12345.6789"));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of("AtomicBoolean true", new AtomicBoolean(true), "true"), Arguments.of("AtomicBoolean false", new AtomicBoolean(false), "false"), Arguments.of("AtomicInteger", new AtomicInteger(256), "256"), Arguments.of("AtomicLong", new AtomicLong(9876543210L), "9876543210"));
    }

    static Stream<Arguments> dateTimeProvider() {
        // java.util.Date uses the default toString() which includes the timezone.
        // 2021-01-01T00:00:00Z
        Date date = new Date(1609459200000L);
        // e.g. "Fri Jan 01 00:00:00 UTC 2021"
        String dateString = date.toString();
        LocalDate localDate = LocalDate.of(2022, 12, 31);
        LocalDateTime localDateTime = LocalDateTime.of(2023, 3, 15, 13, 45, 30);
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2024, 7, 4, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        // 2023-01-01 00:59:59.000
        Timestamp timestamp = new Timestamp(1672531199000L);
        // add nanoseconds
        timestamp.setNanos(123456789);
        return Stream.of(Arguments.of("java.util.Date (UTC)", date, dateString), Arguments.of("LocalDate ISO‑8601", localDate, "2022-12-31"), Arguments.of("LocalDateTime ISO‑8601", localDateTime, "2023-03-15T13:45:30"), Arguments.of("ZonedDateTime with zone", zonedDateTime, "2024-07-04T12:00:00+02:00[Europe/Paris]"), Arguments.of("Timestamp with nanos", timestamp, "2023-01-01 00:59:59.123456789"));
    }

    static Stream<Arguments> bufferProvider() {
        CharBuffer nonEmptyCharBuffer = CharBuffer.wrap("abc");
        CharBuffer emptyCharBuffer = CharBuffer.wrap("");
        // "xyz"
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[] { 120, 121, 122 });
        ByteBuffer emptyByteBuffer = ByteBuffer.wrap(new byte[0]);
        return Stream.of(Arguments.of("Non‑empty CharBuffer", nonEmptyCharBuffer, "abc"), Arguments.of("Empty CharBuffer", emptyCharBuffer, ""), Arguments.of("ByteBuffer with UTF‑8 bytes", byteBuffer, "xyz"), Arguments.of("Empty ByteBuffer", emptyByteBuffer, ""));
    }

    static Stream<Arguments> unsupportedProvider() {
        Thread thread = new Thread();
        int[] intArray = new int[] { 1, 2, 3 };
        return Stream.of(Arguments.of("Thread (no conversion registered)", thread), Arguments.of("int[] array (unsupported)", intArray));
    }

//     @Test
//     @DisplayName("convert2String returns empty string for null input")
//     void testNullInputReturnsEmptyString() {
//         Object input = null;
//         String result = Converter.convert2String(input);
//         assertEquals("", result, "Null input should be converted to an empty string");
//     }

//     @Test
//     @DisplayName("convert2String returns the same string when input is a String")
//     void testStringInputIsReturnedUnchanged() {
//         String input = "Hello, World!";
//         String result = Converter.convert2String(input);
//         assertEquals(input, result, "A String input should be returned unchanged");
//     }

//     @Test
//     @DisplayName("convert2String correctly converts an Integer to its textual representation")
//     void testIntegerConversion() {
//         Integer input = 42;
//         String result = Converter.convert2String(input);
//         assertEquals("42", result, "Integer should be converted to its decimal string representation");
//     }

//     @Test
//     @DisplayName("convert2String correctly converts a LocalDate to ISO‑8601 format")
//     void testLocalDateConversion() {
//         LocalDate input = LocalDate.of(2023, 3, 14);
//         String result = Converter.convert2String(input);
//         assertEquals("2023-03-14", result);
//     }

//     @Test
//     @DisplayName("convert2String correctly converts a LocalDateTime to ISO‑8601 format")
//     void testLocalDateTimeConversion() {
//         LocalDateTime input = LocalDateTime.of(2023, 3, 14, 15, 9, 26);
//         String result = Converter.convert2String(input);
//         assertEquals("2023-03-14T15:09:26", result);
//     }

//     @Test
//     @DisplayName("convert2String correctly converts a UUID to its standard string form")
//     void testUuidConversion() {
//         UUID input = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
//         String result = Converter.convert2String(input);
//         assertEquals("123e4567-e89b-12d3-a456-426614174000", result);
//     }

//     @Test
//     @DisplayName("convert2String falls back to toString() for an unsupported custom type")
//     void testCustomObjectConversionFallsBackToToString() {
//         class Custom {
// 
//             @Override
//             public String toString() {
//                 return "custom-value";
//             }
//         }
//         Custom input = new Custom();
//         String result = Converter.convert2String(input);
//         assertEquals("custom-value", result);
//     }

    /**
     * Primitive and wrapper types (including edge cases) **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("primitiveWrapperProvider")
//     @DisplayName("Primitive and wrapper conversions")
//     void testPrimitiveAndWrapperConversions(String description, Object input, String expected) {
//         String result = Converter.convert2String(input);
//         assertEquals(expected, result, description);
//     }

    /**
     * Number wrapper types (BigInteger, BigDecimal) **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("bigNumberProvider")
//     @DisplayName("BigInteger and BigDecimal conversions")
//     void testBigNumberConversions(String description, Object input, String expected) {
//         String result = Converter.convert2String(input);
//         assertEquals(expected, result, description);
//     }

    /**
     * Atomic types **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("atomicProvider")
//     @DisplayName("Atomic type conversions")
//     void testAtomicConversions(String description, Object input, String expected) {
//         String result = Converter.convert2String(input);
//         assertEquals(expected, result, description);
//     }

    /**
     * Date and time types **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dateTimeProvider")
//     @DisplayName("Date/Time conversions")
//     void testDateTimeConversions(String description, Object input, String expected) {
//         String result = Converter.convert2String(input);
//         assertEquals(expected, result, description);
//     }

    /**
     * Buffer types **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("bufferProvider")
//     @DisplayName("CharBuffer and ByteBuffer conversions")
//     void testBufferConversions(String description, Object input, String expected) {
//         String result = Converter.convert2String(input);
//         assertEquals(expected, result, description);
//     }

    /**
     * Collection and Map types **
     */
//     @Test
//     @DisplayName("List conversion uses default toString representation")
//     void testListConversion() {
//         List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
//         String result = Converter.convert2String(list);
//         assertEquals("[1, 2, 3]", result);
//     }

//     @Test
//     @DisplayName("Set conversion uses default toString representation (order not guaranteed)")
//     void testSetConversion() {
//         Set<String> set = new LinkedHashSet<>(Arrays.asList("a", "b"));
//         String result = Converter.convert2String(set);
//         assertEquals("[a, b]", result);
//     }

//     @Test
//     @DisplayName("Map conversion uses default toString representation")
//     void testMapConversion() {
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put("key1", "value1");
//         map.put("key2", 2);
//         String result = Converter.convert2String(map);
//         assertEquals("{key1=value1, key2=2}", result);
//     }

    /**
     * Custom object with overridden toString **
     */
//     @Test
//     @DisplayName("Custom POJO with overridden toString is used")
//     void testCustomPojoToString() {
//         class TestPojo {
// 
//             private final String name = "Alice";
// 
//             private final int age = 30;
// 
//             @Override
//             public String toString() {
//                 return "TestPojo{name='Alice', age=30}";
//             }
//         }
//         TestPojo pojo = new TestPojo();
//         String result = Converter.convert2String(pojo);
//         assertEquals("TestPojo{name='Alice', age=30}", result);
//     }

    /**
     * Unsupported type conversions – expect IllegalArgumentException **
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedProvider")
//     @DisplayName("Unsupported types should throw IllegalArgumentException")
//     void testUnsupportedConversions(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2String(input), description);
//     }

    /**
     * Invalid UTF‑8 content in ByteBuffer – expect MalformedInputException **
     */
//     @Test
//     @DisplayName("ByteBuffer with malformed UTF‑8 should raise MalformedInputException")
//     void testInvalidByteBufferThrows() {
//         // 0x00 (valid), 0xFF (invalid continuation), 0x00 (valid)
//         byte[] malformed = new byte[] { 0x0, (byte) 0xFF, 0x0 };
//         ByteBuffer buffer = ByteBuffer.wrap(malformed);
//         assertThrows(MalformedInputException.class, () -> Converter.convert2String(buffer), "Expected conversion to fail with MalformedInputException for invalid UTF‑8");
//     }

    /**
     * Propagation of exceptions thrown from toString() **
     */
//     @Test
//     @DisplayName("Exception thrown from object's toString() should propagate")
//     void testToStringExceptionPropagation() {
//         class BrokenPojo {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("broken toString");
//             }
//         }
//         BrokenPojo broken = new BrokenPojo();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Converter.convert2String(broken), "convert2String must propagate exceptions from toString()");
//         assertEquals("broken toString", ex.getMessage());
//     }
}