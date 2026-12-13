package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class YearConversions_toString_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // A mock is enough because the method under test never touches the converter.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Provides arguments for {@link #testToStringExceptions(Object, Converter, Class, String)}.
     *
     * <ul>
     *   <li>Null {@code from} (any {@code converter}) → {@link NullPointerException}</li>
     *   <li>Invalid type for {@code from} (e.g., a {@link String}) → {@link ClassCastException}</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// case 1: both arguments null – NPE occurs when trying to cast null to Year
        Arguments.of(// from
        null, // converter
        null, NullPointerException.class, "Passing a null 'from' argument should cause NullPointerException"), // case 2: from is a String, converter null – cast fails -> ClassCastException
        Arguments.of(// from
        "2023", // converter
        null, ClassCastException.class, "Providing a non‑Year source should trigger ClassCastException"));
    }

    @Test
    @DisplayName("toString returns the correct Year string")
    void testToStringReturnsYearString() {
        // given
        Year year = Year.of(2023);
        // when
        String result = YearConversions.toString(year, converter);
        // then
        assertEquals("2023", result, "Year.toString() should produce the year number as a string");
    }

    @Test
    @DisplayName("toString throws NullPointerException when source is null")
    void testToStringWithNullSource() {
        // given
        Object nullYear = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toString(nullYear, converter), "Calling toString with a null source should throw NPE");
    }

    @Test
    @DisplayName("toString throws ClassCastException for incompatible source type")
    void testToStringWithInvalidSourceType() {
        // given
        Object notAYear = "2023";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toString(notAYear, converter), "Calling toString with a non‑Year source should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    @DisplayName("toString exception handling")
    void testToStringExceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> YearConversions.toString(from, conv), description);
    }
}
