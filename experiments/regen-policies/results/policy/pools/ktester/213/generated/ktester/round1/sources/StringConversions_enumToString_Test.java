package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class StringConversions_enumToString_Test {

    private static Converter converter;

    // enumToString does not use it
    private static final Converter CONVERTER = null;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter is not used by enumToString, but we create one to
        // satisfy the method signature for the “standard” cases.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference
        converter = null;
    }

//     private static Stream<Arguments> provideSuccessfulEnumToString() {
//         // A Mockito mock – we will later verify no interaction.
//         Converter mockConverter = mock(Converter.class);
//         // A mock that throws if any method is called (should never be touched).
//         Converter explodingConverter = mock(Converter.class, invocation -> {
//             throw new RuntimeException("ExplodingConverter should not be invoked");
//         });
//         return Stream.of(// Standard cases – null converter
//         Arguments.of(TestEnum.FIRST, null, "FIRST"), Arguments.of(TestEnum.SECOND, null, "SECOND"), // Different enum type
//         Arguments.of(AnotherEnum.ALPHA, null, "ALPHA"), Arguments.of(AnotherEnum.BETA, null, "BETA"), // Enum with overridden toString()
//         Arguments.of(ToStringOverrideEnum.GAMMA, null, "GAMMA"), // Converter that would explode if touched – should still work
//         Arguments.of(TestEnum.FIRST, explodingConverter, "FIRST"), // Mockito mock – we will later verify no interaction
//         Arguments.of(TestEnum.SECOND, mockConverter, "SECOND"));
//     }

//     @Test
//     void enumToString_returnsEnumName() {
//         // GIVEN
//         Sample value = Sample.SECOND;
//         // WHEN
//         String result = StringConversions.enumToString(value, CONVERTER);
//         // THEN
//         assertEquals("SECOND", result);
//     }

    @Test
    void enumToString_nullEnum_throwsNullPointerException() {
        // GIVEN
        Object nullEnum = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.enumToString(nullEnum, CONVERTER));
    }

    @Test
    void enumToString_nonEnum_throwsClassCastException() {
        // GIVEN
        Object notAnEnum = "I am a String";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.enumToString(notAnEnum, CONVERTER));
    }

    /**
     * Verifies that a Mockito mock passed as the {@code Converter} argument is
     * never interacted with.  The verification is separate from the
     * parameterized test above to keep the assertions clear.
     */
//     @Test
//     void enumToString_doesNotInteractWithConverterMock() {
//         // GIVEN
//         Converter mockConverter = mock(Converter.class);
//         TestEnum value = TestEnum.SECOND;
//         // WHEN
//         String result = StringConversions.enumToString(value, mockConverter);
//         // THEN
//         assertEquals("SECOND", result);
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void enumToString_nonEnumObjectWithMockConverter_throwsClassCastException() {
//         // GIVEN
//         Object notAnEnum = new Object();
//         Converter mockConverter = mock(Converter.class);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> StringConversions.enumToString(notAnEnum, mockConverter));
//     }

    @ParameterizedTest
    @MethodSource("provideSuccessfulEnumToString")
    void enumToString_successful(Object enumValue, Converter converter, String expected) {
        // WHEN
        String result = StringConversions.enumToString(enumValue, converter);
        // THEN
        assertEquals(expected, result);
    }
}