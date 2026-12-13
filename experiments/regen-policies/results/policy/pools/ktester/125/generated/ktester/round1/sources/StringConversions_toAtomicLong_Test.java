package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter instance for each test.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsExpectedValue() {
        // given
        String source = "12345";
        // when
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(12345L, result.get(), "AtomicLong value should match the numeric string");
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        // given
        Long source = 9876L;
        // when
        // The conversion method expects a String, so we pass the string representation.
        AtomicLong result = StringConversions.toAtomicLong(source.toString(), converter);
        // then
        assertNotNull(result);
        assertEquals(9876L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        // given
        Object source = null;
        // when
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get(), "Null source should be converted to 0");
    }

    @Test
    void toAtomicLong_fromInvalidString_throwsNumberFormatException() {
        // given
        String source = "not-a-number";
        // when / then
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicLong(source, converter), "Converting a non‑numeric string should throw NumberFormatException");
    }

    @Test
    void toAtomicLong_fromDouble_convertsViaLongCasting() {
        // given
        Double source = 42.99;
        // when
        // Pass the string representation; the conversion will truncate the decimal part.
        AtomicLong result = StringConversions.toAtomicLong(source.toString(), converter);
        // then
        assertNotNull(result);
        assertEquals(42L, result.get(), "The built‑in conversion for Double → Long truncates the decimal part.");
    }

//     @ParameterizedTest(name = "[{index}] from={0} (converter={1}) → {2}")
//     @MethodSource("validInputProvider")
//     void toAtomicLong_validInputs(Object from, Converter customConverter, long expected) {
//         AtomicLong result = StringConversions.toAtomicLong(from, customConverter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " but got " + result.get());
//     }

//     @ParameterizedTest(name = "[{index}] from={0} (converter={1}) → throws {2}")
//     @MethodSource("invalidInputProvider")
//     void toAtomicLong_invalidInputs(Object from, Converter customConverter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> StringConversions.toAtomicLong(from, customConverter));
//     }

    @Test
    void toAtomicLong_fromInvalidString_throwsIllegalArgumentException() {
        // given
        String source = "not-a-number";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicLong(source, converter), "Converting a non‑numeric string should throw IllegalArgumentException");
    }
}