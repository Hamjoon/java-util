package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

/**
 * Unit tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class NumberConversions_toDouble_Test{

    /** A mock {@link Converter} – the method under test does not use it, but it must be supplied. */
    @Mock
    Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises the @Mock fields.
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global teardown required.
    }

    @Test
    void toDouble_withInteger_returnsCorrectDouble() {
        Integer source = 42;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(42.0d, result, 0.000001);
    }

    @Test
    void toDouble_withDouble_returnsSameValue() {
        Double source = 3.14159;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(3.14159d, result, 0.000001);
    }

    @Test
    void toDouble_withLong_returnsCorrectDouble() {
        Long source = 123L;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(123.0d, result, 0.000001);
    }

    @Test
    void toDouble_withBigDecimal_returnsCorrectDouble() {
        BigDecimal source = new BigDecimal("123.456");
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(123.456d, result, 0.000001);
    }

    @Test
    void toDouble_withNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDouble(null, converter));
    }
}