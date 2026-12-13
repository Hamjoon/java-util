package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBoolean_Test {

    /**
     * Shared Converter instance – the method under test does not use it, but it must be supplied.
     */
    private static Converter converter;

    @Mock
    private Converter // Mockito will initialise this mock
    mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    @Test
    void toBoolean_returnsTrue_whenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        // then
        assertTrue(result, "Expected true when the AtomicBoolean holds true");
    }

    @Test
    void toBoolean_returnsFalse_whenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        // then
        assertFalse(result, "Expected false when the AtomicBoolean holds false");
    }

    @Test
    void toBoolean_throwsNullPointerException_whenSourceIsNull() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBoolean(source, converter), "Expected NPE when the source object is null");
    }

    @Test
    void toBoolean_throwsClassCastException_whenSourceIsNotAtomicBoolean() {
        // given
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBoolean(source, converter), "Expected ClassCastException when the source is not an AtomicBoolean");
    }

    @Test
    void toBoolean_returnsTrue_whenConverterIsNull() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, null);
        // then
        assertTrue(result, "Method should ignore a null Converter and still return the boolean value");
    }

    @Test
    void toBoolean_returnsTrue_whenConverterIsMock() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // No stubbing needed – the method does not interact with the Converter.
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, mockConverter);
        // then
        assertTrue(result, "Method should ignore a mock Converter and still return the boolean value");
        // Verify that the mock was never used (optional sanity check)
        verifyNoInteractions(mockConverter);
    }
}