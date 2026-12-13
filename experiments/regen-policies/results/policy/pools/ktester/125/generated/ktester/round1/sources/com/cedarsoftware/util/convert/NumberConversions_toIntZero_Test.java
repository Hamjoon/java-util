package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.stream.Stream;
import java.util.concurrent.atomic.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toIntZero_Test {

    /**
     * A shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /**
     * A shared {@link Converter} instance used for simple non‑mocked tests.
     */
    private static Converter realConverter;

    /**
     * Simple user‑defined class to verify that *any* object type is ignored.
     */
    private static final class Foo {
        // No fields or methods – just a placeholder type.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not depend on the Converter implementation,
        // therefore a simple Mockito mock is sufficient.
        realConverter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
        realConverter = null;
    }

    /**
     * Supplies a stream of arguments representing every test case described
     * in the provided JSON.  Each argument consists of:
     * <ul>
     *   <li>the {@code from} object to pass to {@code toIntZero}</li>
     *   <li>a {@link Converter} instance (real, simple mock, or throwing mock)</li>
     * </ul>
     */
    private static Stream<Arguments> provideToIntZeroCases() {
        // Simple mock that does nothing – the method never calls it.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock that throws on any interaction – verifies the method truly ignores the converter.
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be invoked");
        });
        return Stream.of(// -----------------------------------------------------------------
        // Group: NumberConversions.toIntZero
        // -----------------------------------------------------------------
        Arguments.of(null, null, "Both arguments null"), Arguments.of("anyString", null, "Non‑null source, null converter"), Arguments.of(12345, mockConverter, "Numeric source with mock converter"), Arguments.of(new java.util.Date(), mockConverter, "Date source with mock converter"), Arguments.of(new BigDecimal("123.456"), mockConverter, "BigDecimal source with mock converter"), Arguments.of(new AtomicInteger(99), mockConverter, "AtomicInteger source with mock converter"), Arguments.of(new Object(), mockConverter, "Arbitrary object with mock converter"), // -----------------------------------------------------------------
        // Additional cases
        // -----------------------------------------------------------------
        Arguments.of(null, mockConverter, "Null source with non‑null mock converter"), Arguments.of(Long.valueOf(123L), mockConverter, "Long wrapper source"), Arguments.of(Double.valueOf(12.34), mockConverter, "Double wrapper source"), Arguments.of(Float.valueOf(5.6f), mockConverter, "Float wrapper source"), Arguments.of(Short.valueOf((short) 7), mockConverter, "Short wrapper source"), Arguments.of(Byte.valueOf((byte) 9), mockConverter, "Byte wrapper source"), Arguments.of(new BigInteger("12345678901234567890"), mockConverter, "BigInteger source"), Arguments.of(new int[] { 1, 2, 3 }, mockConverter, "Primitive array source"), Arguments.of(Collections.emptyList(), mockConverter, "Empty List source"), Arguments.of(new HashMap<>(), mockConverter, "Empty Map source"), Arguments.of(new Foo(), mockConverter, "Custom Foo object source"), Arguments.of(new AtomicLong(42L), mockConverter, "AtomicLong source"), Arguments.of(new AtomicBoolean(true), mockConverter, "AtomicBoolean source"), Arguments.of(Instant.now(), mockConverter, "Instant source"), Arguments.of(LocalDate.now(), mockConverter, "LocalDate source"), Arguments.of(new Object(), throwingMock, "Mock converter that throws if invoked"));
    }

    @Test
    void toIntZeroAlwaysReturnsZero() {
        Object[] testValues = { null, "123", 456, 78.9, new Object(), new int[] { 1, 2, 3 }, Boolean.TRUE, new java.util.Date() };
        for (Object from : testValues) {
            Integer result = NumberConversions.toIntZero(from, realConverter);
            assertNotNull(result, "Result should never be null");
            assertEquals(0, result.intValue(), () -> "Expected 0 for input: " + (from == null ? "null" : from.getClass().getSimpleName()));
        }
    }

    @Test
    void toIntZeroWithNullConverterReturnsZero() {
        // The method does not depend on the Converter, so passing null is safe.
        Integer result = NumberConversions.toIntZero("any value", null);
        assertNotNull(result);
        assertEquals(0, result.intValue());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToIntZeroCases")
    void toIntZeroReturnsZeroForAllInputs(Object from, Converter converter, String description) {
        // Act
        Integer result = NumberConversions.toIntZero(from, converter);
        // Assert – the method must always return the shared constant zero.
        assertNotNull(result, () -> "Result should never be null for case: " + description);
        assertEquals(0, result.intValue(), () -> "Expected 0 for case: " + description + ", but got " + result);
    }
}
