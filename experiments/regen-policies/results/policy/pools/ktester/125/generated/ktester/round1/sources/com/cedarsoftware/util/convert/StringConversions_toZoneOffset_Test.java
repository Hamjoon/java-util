package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneOffset_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is not used by the method under test, but we provide a real instance
        // to satisfy the method signature.  ConverterOptions is abstract, so we create an
        // anonymous subclass instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> provideNullOrEmpty() {
        return Stream.of(// null input
        arguments((Object) null), // empty string
        arguments(""));
    }

    private static Stream<Arguments> provideValidOffsets() {
        return Stream.of(// simple positive / negative offsets
        arguments("+02:00", "+02:00"), arguments("-05:00", "-05:00"), arguments("Z", "Z"), // edge offsets
        arguments("+18:00", "+18:00"), arguments("-18:00", "-18:00"), arguments("+00:00", "Z"), arguments("-00:00", "Z"), // alternative valid formats
        arguments("+02", "+02:00"), arguments("-05", "-05:00"), arguments("+0200", "+02:00"), arguments("-0530", "-05:30"), arguments("+02:30", "+02:30"));
    }

    private static Stream<Arguments> provideInvalidOffsets() {
        return Stream.of(// generic invalid strings
        arguments("invalid", "Unknown time-zone offset: 'invalid'"), arguments(" +02:00 ", "Unknown time-zone offset: ' +02:00 '"), // out‑of‑range offsets
        arguments("+19:00", "Unknown time-zone offset: '+19:00'"), arguments("-19:00", "Unknown time-zone offset: '-19:00'"), arguments("+18:01", "Unknown time-zone offset: '+18:01'"), // offsets with seconds (unsupported)
        arguments("+02:00:30", "Unknown time-zone offset: '+02:00:30'"), arguments("-05:15:45", "Unknown time-zone offset: '-05:15:45'"), // malformed strings
        arguments("+", "Unknown time-zone offset: '+'"), arguments("-", "Unknown time-zone offset: '-'"), arguments("+0", "Unknown time-zone offset: '+0'"), arguments("++02:00", "Unknown time-zone offset: '++02:00'"), arguments("GMT+02:00", "Unknown time-zone offset: 'GMT+02:00'"), arguments("Z ", "Unknown time-zone offset: 'Z '"));
    }

    @Test
    void toZoneOffset_validPositiveOffset_returnsCorrectZoneOffset() {
        // given
        String offsetString = "+02:00";
        // when
        ZoneOffset result = StringConversions.toZoneOffset(offsetString, converter);
        // then
        assertEquals(ZoneOffset.of("+02:00"), result);
    }

    @Test
    void toZoneOffset_validZeroOffset_returnsUtc() {
        // given
        String offsetString = "Z";
        // when
        ZoneOffset result = StringConversions.toZoneOffset(offsetString, converter);
        // then
        assertEquals(ZoneOffset.UTC, result);
    }

    @Test
    void toZoneOffset_emptyString_returnsNull() {
        // given
        String offsetString = "";
        // when
        ZoneOffset result = StringConversions.toZoneOffset(offsetString, converter);
        // then
        assertNull(result);
    }

    @Test
    void toZoneOffset_nullInput_returnsNull() {
        // given
        Object offsetString = null;
        // when
        ZoneOffset result = StringConversions.toZoneOffset(offsetString, converter);
        // then
        assertNull(result);
    }

    @Test
    void toZoneOffset_invalidString_throwsIllegalArgumentException() {
        // given
        String offsetString = "invalid";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneOffset(offsetString, converter));
        assertTrue(ex.getMessage().contains("Unknown time-zone offset: 'invalid'"));
    }

    /* -----------------------------------------------------------
     *  Null / empty handling
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "nullOrEmpty[{index}] from={0}")
    @MethodSource("provideNullOrEmpty")
    void toZoneOffset_nullOrEmpty_returnsNull(Object from) {
        // When the input is null or empty, the method should return null.
        ZoneOffset result = StringConversions.toZoneOffset(from, converter);
        assertNull(result);
    }

    /* -----------------------------------------------------------
     *  Valid offsets (including edge cases and alternative formats)
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "validOffset[{index}] from=''{0}'' => expected=''{1}''")
    @MethodSource("provideValidOffsets")
    void toZoneOffset_validOffsets(Object from, String expectedRepresentation) {
        // The method should parse the string and return the corresponding ZoneOffset.
        ZoneOffset result = StringConversions.toZoneOffset(from, converter);
        ZoneOffset expected = expectedRepresentation.equals("Z") ? ZoneOffset.UTC : ZoneOffset.of(expectedRepresentation);
        assertEquals(expected, result);
    }

    /* -----------------------------------------------------------
     *  Invalid offsets – must throw IllegalArgumentException
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "invalidOffset[{index}] from=''{0}''")
    @MethodSource("provideInvalidOffsets")
    void toZoneOffset_invalidOffsets(Object from, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneOffset(from, converter));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] does not contain expected fragment [" + expectedMessageFragment + "]");
    }

    /* -----------------------------------------------------------
     *  Non‑String input – should raise ClassCastException
     * ----------------------------------------------------------- */
    @Test
    void toZoneOffset_nonStringInput_throwsClassCastException() {
        Object nonString = Integer.valueOf(5);
        assertThrows(ClassCastException.class, () -> StringConversions.toZoneOffset(nonString, converter));
    }
}
