package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class NumberConversions_toIntZero_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #toIntZero_behaviour(Object, Converter, String)}.
     *
     * <p>Complex objects are instantiated directly; a Mockito mock is used for the
     * dummy {@link Converter} where the JSON test data specifies a non‑null converter.</p>
     */
    private static Stream<Arguments> provideToIntZeroCases() {
        // Dummy converter – its behaviour is irrelevant because the method ignores it
        Converter dummyConverter = mock(Converter.class);
        return Stream.of(// 1. Both arguments null
        Arguments.of(null, null, "Both arguments are null – method should still return Integer zero."), // 2. Primitive wrapper (Integer) with null converter
        Arguments.of(Integer.valueOf(123), null, "Non‑null primitive wrapper as source, no converter – should ignore the value and return zero."), // 3. String source with a dummy converter
        Arguments.of("42", dummyConverter, "String source with a dummy Converter implementation – method must still return zero."), // 4. java.util.Date instance with dummy converter
        Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00Z")), dummyConverter, "Complex object (Date) with a Converter – result must be Integer zero."), // 5. java.math.BigDecimal with dummy converter
        Arguments.of(new BigDecimal("12345.678"), dummyConverter, "BigDecimal source with a Converter – method should not perform conversion and return zero."), // 6. Boolean true with null converter
        Arguments.of(Boolean.TRUE, null, "Boolean source (true) with null converter – method must still return Integer zero."), // 7. Character 'A' with dummy converter
        Arguments.of('A', dummyConverter, "Character source with a dummy Converter – result should be zero regardless of the character."), // 8. java.math.BigInteger with dummy converter
        Arguments.of(new BigInteger("9876543210123456789"), dummyConverter, "Large BigInteger source with a Converter – method must ignore the value and return zero."), // 9. AtomicInteger with null converter
        Arguments.of(new AtomicInteger(5), null, "AtomicInteger source with null converter – still returns Integer zero."), // 10. Primitive int array with dummy converter
        Arguments.of(new int[] { 1, 2, 3 }, dummyConverter, "Array of primitives as source with a Converter – method should not attempt conversion and return zero."), // 11. Arbitrary HashMap with null converter
        Arguments.of(Collections.singletonMap("key", "value"), null, "Arbitrary object (HashMap) with null converter – method must still produce Integer zero."));
    }

    @Test
    void toIntZero_returnsZeroForNullInput() {
        // GIVEN
        Object from = null;
        // WHEN
        Integer result = NumberConversions.toIntZero(from, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(Integer.valueOf(0), result, "toIntZero should always return Integer zero");
    }

    @Test
    void toIntZero_returnsZeroForStringInput() {
        // GIVEN
        Object from = "12345";
        // WHEN
        Integer result = NumberConversions.toIntZero(from, converter);
        // THEN
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    void toIntZero_returnsZeroForNumberInput() {
        // GIVEN
        Object from = 9876L;
        // WHEN
        Integer result = NumberConversions.toIntZero(from, converter);
        // THEN
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    void toIntZero_returnsZeroForCustomObjectInput() {
        // GIVEN
        Object from = new Object();
        // WHEN
        Integer result = NumberConversions.toIntZero(from, converter);
        // THEN
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    void toIntZero_alwaysReturnsSameInstance() {
        // GIVEN
        Object from1 = "a";
        Object from2 = 42;
        // WHEN
        Integer result1 = NumberConversions.toIntZero(from1, converter);
        Integer result2 = NumberConversions.toIntZero(from2, converter);
        // THEN
        assertSame(result1, result2, "Method should return the same constant Integer instance");
    }

    /**
     * Executes the same assertions for a wide range of {@code from} values and
     * {@link Converter} instances (including {@code null}).  All cases are
     * expected to return the constant zero.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToIntZeroCases")
    void toIntZero_behaviour(Object from, Converter conv, String description) {
        // WHEN
        Integer result = NumberConversions.toIntZero(from, conv);
        // THEN
        assertNotNull(result, description);
        assertEquals(Integer.valueOf(0), result, description);
        // The method returns a constant, so the same instance should be returned each time
        assertSame(CommonValues.INTEGER_ZERO, result, description);
    }

    @Test
    void toIntZero_alwaysReturnsSameInstanceAcrossDifferentCalls() {
        // GIVEN
        Object from1 = "a";
        Object from2 = 42;
        Converter dummy = mock(Converter.class);
        // WHEN
        Integer result1 = NumberConversions.toIntZero(from1, dummy);
        Integer result2 = NumberConversions.toIntZero(from2, dummy);
        // THEN
        assertSame(result1, result2, "Method should always return the same constant Integer instance");
    }
}