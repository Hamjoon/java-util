package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicInteger_Test {

    @Mock
    private Converter // the Converter is not used by the method, but we verify that.
    mockConverter;

    // for manual Mockito init/close when not using @ExtendWith
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed if @ExtendWith(MockitoExtension.class) is removed)
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the method under test never interacts with the Converter instance.
        verifyNoInteractions(mockConverter);
        // Close the Mockito resources.
        mocks.close();
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     *
     * @return a stream of arguments for {@link #testToAtomicInteger(Object, Converter, Object)}
     */
    static Stream<Arguments> provideToAtomicIntegerCases() {
        // A Converter that throws if its {@code convert} method is ever called.
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), any())).thenAnswer(invocation -> {
            throw new RuntimeException("Should not be called");
        });
        // A dummy Converter that does nothing (its convert method will never be invoked in the test).
        Converter dummyConverter = mock(Converter.class);
        return Stream.of(// -----------------------------------------------------------------
        // Valid conversions (group: CharacterConversions.toAtomicInteger)
        // -----------------------------------------------------------------
        Arguments.of(Character.valueOf('A'), null, 65), Arguments.of(Character.valueOf('\u0000'), null, 0), Arguments.of(Character.valueOf('\uFFFF'), null, 65535), Arguments.of(Character.valueOf('0'), dummyConverter, 48), // -----------------------------------------------------------------
        // Additional valid cases (group: CharacterConversions.toAtomicInteger.additionalCases)
        // -----------------------------------------------------------------
        // high‑surrogate
        Arguments.of(Character.valueOf('\uD800'), null, 55296), // low‑surrogate
        Arguments.of(Character.valueOf('\uDC00'), null, 56320), Arguments.of(Character.valueOf('é'), null, 233), Arguments.of(Character.valueOf('\u1234'), null, 4660), // primitive char autoboxed to Object
        Arguments.of((Object) 'Z', null, 90), // using the throwing converter – it must not be called
        Arguments.of(Character.valueOf('M'), throwingConverter, 77), // -----------------------------------------------------------------
        // Exception cases (group: CharacterConversions.toAtomicInteger.exceptionCases)
        // -----------------------------------------------------------------
        Arguments.of(Boolean.TRUE, null, ClassCastException.class), Arguments.of(Byte.valueOf((byte) 7), null, ClassCastException.class), Arguments.of(Short.valueOf((short) 12), null, ClassCastException.class), Arguments.of(Long.valueOf(123L), null, ClassCastException.class), Arguments.of(Float.valueOf(3.14f), null, ClassCastException.class), Arguments.of(Double.valueOf(2.718), null, ClassCastException.class), Arguments.of(java.math.BigInteger.valueOf(1000), null, ClassCastException.class), Arguments.of(java.math.BigDecimal.valueOf(123.45), null, ClassCastException.class), Arguments.of(new Object(), null, ClassCastException.class), Arguments.of(new Object() {

            @Override
            public String toString() {
                return "X";
            }
        }, null, ClassCastException.class), // -----------------------------------------------------------------
        // Invalid type cases that were already covered in the original test class
        // -----------------------------------------------------------------
        Arguments.of("not a char", null, ClassCastException.class), Arguments.of(null, null, NullPointerException.class));
    }

    @Test
    void toAtomicInteger_WithCharacter_ReturnsCorrectAtomicInteger() {
        // given
        Character input = 'Z';
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals((int) input.charValue(), result.get(), "AtomicInteger should contain the numeric value of the character");
    }

    @Test
    void toAtomicInteger_WithPrimitiveChar_ReturnsCorrectAtomicInteger() {
        // given
        // Autoboxing will turn primitive char into Character when passed as Object
        Object input = 'a';
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // then
        assertEquals((int) 'a', result.get(), "AtomicInteger should contain the numeric value of the primitive char");
    }

    @Test
    void toAtomicInteger_WithInvalidType_ThrowsClassCastException() {
        // given
        Object input = "not a char";
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicInteger(input, mockConverter), "Casting a non‑char object should throw ClassCastException");
    }

    @Test
    void toAtomicInteger_WithNullFrom_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicInteger(input, mockConverter), "Passing null should result in NullPointerException when casting to char");
    }

    @Test
    void toAtomicInteger_IgnoresConverterParameter() {
        // given
        Character input = 'K';
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // then
        assertEquals((int) 'K', result.get(), "Result must be based solely on the input character");
        // The verification of no interactions is performed in @AfterEach.
    }

    /**
     * Parameterized test that covers all valid conversions and all expected exception cases.
     *
     * @param from      the input object passed as the {@code from} parameter
     * @param converter the {@link Converter} instance supplied (may be {@code null})
     * @param expected  either an {@link Integer} representing the expected AtomicInteger value,
     *                  or a {@link Class} of the exception that should be thrown
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={1}")
    @MethodSource("provideToAtomicIntegerCases")
    void testToAtomicInteger(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> CharacterConversions.toAtomicInteger(from, converter), "Expected exception was not thrown");
        } else {
            // Expected a successful conversion
            AtomicInteger result = CharacterConversions.toAtomicInteger(from, converter);
            assertNotNull(result, "Result should not be null");
            assertEquals(expected, result.get(), "AtomicInteger should contain the numeric value of the character");
        }
    }
}