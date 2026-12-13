package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toInt_Test {

    @Mock
    private Converter // mock – behaviour not required
    mockConverter;

    private AutoCloseable mocks;

    /**
     * Simple dummy implementation – does nothing, just satisfies the type.
     */
//     static class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito openMocks resource.
        if (mocks != null) {
            mocks.close();
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> booleanAndDummyConverterProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, Integer.valueOf(1)), Arguments.of(Boolean.FALSE, Integer.valueOf(0)), // Using Boolean.valueOf to avoid deprecated constructors
        Arguments.of(Boolean.valueOf(true), Integer.valueOf(1)), Arguments.of(Boolean.valueOf(false), Integer.valueOf(0)));
    }

    @Test
    void toInt_whenTrue_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Integer result = BooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "Conversion of Boolean.TRUE should return Integer 1");
    }

    @Test
    void toInt_whenFalse_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Integer result = BooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(0), result, "Conversion of Boolean.FALSE should return Integer 0");
    }

    @Test
    void toInt_whenNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toInt(source, mockConverter), "Passing null should result in NullPointerException because of the cast to Boolean");
    }

    @Test
    void toInt_whenNonBoolean_throwsClassCastException() {
        // given: a String is not a Boolean
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toInt(source, mockConverter), "A non‑Boolean input should cause a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: from={0}, expected={1}")
    @MethodSource("booleanAndDummyConverterProvider")
    void toInt_withDummyConverter_returnsExpected(Object from, Integer expected) {
        // given – a plain mock that does nothing
        Converter dummy = Mockito.mock(Converter.class);
        // when
        Integer result = BooleanConversions.toInt(from, dummy);
        // then
        assertEquals(expected, result, () -> "Conversion of " + from + " should return " + expected);
    }

    @Test
    void toInt_withThrowingConverter_ignoresConverter_true() {
        // given: a mock that throws on *any* method call
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        Boolean source = Boolean.TRUE;
        // when
        Integer result = BooleanConversions.toInt(source, throwingConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "Even with a throwing converter, true should map to 1");
        // Verify that no interaction with the converter happened.
        Mockito.verifyNoInteractions(throwingConverter);
    }

    @Test
    void toInt_withThrowingConverter_ignoresConverter_false() {
        // given
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        Boolean source = Boolean.FALSE;
        // when
        Integer result = BooleanConversions.toInt(source, throwingConverter);
        // then
        assertEquals(Integer.valueOf(0), result, "Even with a throwing converter, false should map to 0");
        Mockito.verifyNoInteractions(throwingConverter);
    }

    @Test
    void toInt_withRegularMockConverter_noInteraction() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Integer result = BooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "Result should be 1 for Boolean.TRUE even when a mock converter is supplied");
        // The method must not call any method on the converter.
        Mockito.verifyNoInteractions(mockConverter);
    }
}