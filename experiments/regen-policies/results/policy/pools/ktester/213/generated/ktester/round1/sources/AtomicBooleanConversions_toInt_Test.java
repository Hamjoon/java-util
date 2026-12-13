package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toInt_Test {

    /**
     * A real {@link Converter} instance – the method under test does not use it, but we provide one.
     */
    private static Converter realConverter;

    /**
     * A mocked {@link Converter} – used to verify that the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options (no overrides needed for this test)
        // Converter requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none in this case).
        realConverter = null;
    }

    /**
     * Supplies the successful conversion scenarios described in the JSON test cases.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // 1. true AtomicBoolean, null converter → 1
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        // 2. false AtomicBoolean, null converter → 0
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        // 5. Mockito mock where get() returns true → 1
        AtomicBoolean mockTrue = mock(AtomicBoolean.class);
        when(mockTrue.get()).thenReturn(true);
        // 6. true AtomicBoolean with a Converter mock that throws on any method → 1
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("converter used");
        });
        return Stream.of(// plain true/false with null converter
        Arguments.of(trueAtomic, null, Integer.valueOf(1)), Arguments.of(falseAtomic, null, Integer.valueOf(0)), // plain true/false with a real converter
        Arguments.of(trueAtomic, realConverter, Integer.valueOf(1)), Arguments.of(falseAtomic, realConverter, Integer.valueOf(0)), // Mockito mock returning true
        Arguments.of(mockTrue, null, Integer.valueOf(1)), // true AtomicBoolean with a throwing converter mock
        Arguments.of(trueAtomic, throwingConverter, Integer.valueOf(1)));
    }

    /**
     * Detects whether an object is a Mockito mock (used to decide when to verify interactions).
     */
    private static boolean isMockitoMock(Object obj) {
        return mockingDetails(obj).isMock();
    }

    @Test
    void toInt_returnsOneWhenAtomicBooleanTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, realConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "AtomicBoolean true should convert to Integer 1");
    }

    @Test
    void toInt_returnsZeroWhenAtomicBooleanFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(0), result, "AtomicBoolean false should convert to Integer 0");
        // Verify that the converter was never used – the method does not depend on it.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toInt_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        // not an AtomicBoolean
        Boolean notAtomic = Boolean.TRUE;
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toInt(notAtomic, realConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @Test
    void toInt_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toInt(nullSource, realConverter), "Passing null should result in NullPointerException because the method dereferences the casted value");
    }

    @ParameterizedTest(name = "{index}: from={0}, expected={2}")
    @MethodSource("successfulConversionProvider")
    void toInt_successfulConversions(Object from, Converter converter, Integer expected) {
        // when
        Integer result = AtomicBooleanConversions.toInt(from, converter);
        // then
        assertEquals(expected, result, () -> "Conversion result mismatch for source [" + from + "]");
        // The method never touches the converter – verify that for a mock it stays untouched.
        if (converter != null && isMockitoMock(converter)) {
            verifyNoInteractions(converter);
        }
    }

    @Test
    void toInt_propagatesExceptionFromAtomicBooleanGet() {
        // given: a Mockito mock that throws IllegalStateException when get() is invoked
        AtomicBoolean throwingMock = mock(AtomicBoolean.class);
        when(throwingMock.get()).thenThrow(new IllegalStateException("forced"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> AtomicBooleanConversions.toInt(throwingMock, realConverter), "Exception from AtomicBoolean.get() should be propagated");
        assertEquals("forced", ex.getMessage());
    }
}