package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicIntegerConversions_toLocalTime_Test {

    /**
     * Mocked static scope for {@link LongConversions}.
     */
    private MockedStatic<LongConversions> longConversionsMock;

    /**
     * A (mocked) {@link Converter} instance passed to the method under test.
     */
    private Converter converter;

    /**
     * Simple stub implementation of {@link Converter} used for the
     * “valid conversion” test cases. The real behaviour of the converter
     * is irrelevant because the method under test forwards it unchanged
     * to {@link LongConversions#toLocalTime(long, Converter)}.
     */
//     private static final class DummyConverter extends Converter {
        // No additional behaviour needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test so that interactions do not bleed.
        longConversionsMock = Mockito.mockStatic(LongConversions.class);
        converter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid interference with other tests.
        longConversionsMock.close();
    }

    /**
     * Provides the arguments for {@link #toLocalTime_validConversions}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@link AtomicInteger} source value</li>
     *   <li>a {@link Converter} instance (always a {@link DummyConverter})</li>
     *   <li>the {@link LocalTime} we expect the method to return</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        // Use a Mockito mock for Converter – its behaviour is irrelevant for the delegation tests.
        Converter dummy = mock(Converter.class);
        LocalTime midnight = LocalTime.MIDNIGHT;
        LocalTime timeFromLargePositive = LocalTime.of(12, 34, 56);
        LocalTime timeFromNegative = LocalTime.of(23, 59, 59);
        return Stream.of(Arguments.of(new AtomicInteger(0), dummy, midnight), Arguments.of(new AtomicInteger(12_345_678), dummy, timeFromLargePositive), Arguments.of(new AtomicInteger(-1), dummy, timeFromNegative));
    }

    @Test
    void toLocalTime_delegatesToLongConversions_andReturnsResult() {
        // GIVEN
        int atomicValue = 12_345;
        AtomicInteger atomicInteger = new AtomicInteger(atomicValue);
        LocalTime expected = LocalTime.of(12, 34, 56);
        // Mock the static call: LongConversions.toLocalTime(long, Converter) -> expected
        longConversionsMock.when(() -> LongConversions.toLocalTime(eq((long) atomicValue), same(converter))).thenReturn(expected);
        // WHEN
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomicInteger, converter);
        // THEN
        assertEquals(expected, actual, "The returned LocalTime should be the one supplied by LongConversions");
        // Verify that the static method was invoked exactly once with the expected arguments.
        longConversionsMock.verify(() -> LongConversions.toLocalTime(eq((long) atomicValue), same(converter)), times(1));
    }

    @Test
    void toLocalTime_withNegativeAtomicValue_delegatesCorrectly() {
        // GIVEN
        int atomicValue = -42;
        AtomicInteger atomicInteger = new AtomicInteger(atomicValue);
        // arbitrary value for the test
        LocalTime expected = LocalTime.of(23, 59, 59);
        longConversionsMock.when(() -> LongConversions.toLocalTime(eq((long) atomicValue), same(converter))).thenReturn(expected);
        // WHEN
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomicInteger, converter);
        // THEN
        assertEquals(expected, actual);
        longConversionsMock.verify(() -> LongConversions.toLocalTime(eq((long) atomicValue), same(converter)), times(1));
    }

    @Test
    void toLocalTime_nullAtomicInteger_throwsNullPointerException() {
        // GIVEN
        AtomicInteger nullAtomic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicIntegerConversions.toLocalTime(nullAtomic, converter), "A null AtomicInteger should cause a NullPointerException when get() is invoked");
        // No interaction with LongConversions should have happened.
        longConversionsMock.verifyNoInteractions();
    }

    @Test
    void toLocalTime_wrongSourceType_throwsClassCastException() {
        // GIVEN
        Object notAnAtomic = "not an atomic integer";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toLocalTime(notAnAtomic, converter), "Passing a non‑AtomicInteger source should result in a ClassCastException");
        longConversionsMock.verifyNoInteractions();
    }

    @ParameterizedTest(name = "[{index}] AtomicInteger({0}) → expected {2}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(AtomicInteger from, Converter conv, LocalTime expected) {
        // GIVEN – set up the static mock to return the expected LocalTime
        longConversionsMock.when(() -> LongConversions.toLocalTime(eq((long) from.get()), same(conv))).thenReturn(expected);
        // WHEN
        LocalTime actual = AtomicIntegerConversions.toLocalTime(from, conv);
        // THEN
        assertEquals(expected, actual, "The returned LocalTime must be exactly the value supplied by LongConversions");
        longConversionsMock.verify(() -> LongConversions.toLocalTime(eq((long) from.get()), same(conv)), times(1));
    }

    @Test
    void toLocalTime_nullConverter_propagatesExceptionFromLongConversions() {
        // GIVEN
        AtomicInteger atomicInteger = new AtomicInteger(123);
        // Simulate LongConversions throwing NPE when converter is null
        longConversionsMock.when(() -> LongConversions.toLocalTime(eq(123L), isNull())).thenThrow(new NullPointerException("converter is null"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> AtomicIntegerConversions.toLocalTime(atomicInteger, null), "A null Converter should be forwarded to LongConversions, which throws NPE");
        assertEquals("converter is null", ex.getMessage());
        longConversionsMock.verify(() -> LongConversions.toLocalTime(eq(123L), isNull()), times(1));
    }
}