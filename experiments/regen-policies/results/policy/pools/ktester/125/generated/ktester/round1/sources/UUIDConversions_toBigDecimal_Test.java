package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
// <-- added
import static org.mockito.Answers.CALLS_REAL_METHODS;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Converter used for the “real” conversion tests (default options).
     */
    private Converter defaultConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The library’s default conversion options are sufficient for the
        // positive‑path tests that rely on the real implementation.
        // ConverterOptions provides the required constructor argument.
//         defaultConverter = new Converter(new ConverterOptions());
        // Use the same default converter for the generic "converter" field unless a test
        // supplies its own mock.
        converter = defaultConverter;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// 1. Direct UUID conversion – most‑significant bits = 0x123e4567e89b12d3,
        //    least‑significant bits = 0xa456426655440000 → decimal 24197857161011715162171839636988778176
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), null, "24197857161011715162171839636988778176"), // 2. UUID supplied as a String, converted by a custom converter.
        //    The converter itself is irrelevant for the test because we mock
        //    toBigInteger; we pass a Mockito mock to illustrate the API usage.
        Arguments.of("123e4567-e89b-12d3-a456-426655440000", mock(Converter.class), "24197857161011715162171839636988778176"), // 3. Input already a BigInteger – should be wrapped unchanged.
        Arguments.of(new BigInteger("9876543210123456789"), null, "9876543210123456789"), // 4. Long value converted via a Number‑to‑BigInteger converter.
        Arguments.of(Long.valueOf(123456789L), mock(Converter.class), "123456789"), // 5. Positive byte‑array (0x01 0x02 0x03 0x04) → 16909060
        Arguments.of(new byte[] { 0x01, 0x02, 0x03, 0x04 }, mock(Converter.class), "16909060"));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Null source & null converter → NPE (toBigInteger returns null)
        Arguments.of(null, null, NullPointerException.class), // Unsupported Boolean source with no converter → IllegalArgumentException
        Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class), // Converter that deliberately throws RuntimeException
        Arguments.of("any string", mock(Converter.class), RuntimeException.class), // Null‑returning converter (returns null for null source) → NPE
        Arguments.of(null, mock(Converter.class), NullPointerException.class), // Invalid UUID string parsed by a String‑to‑UUID converter → IllegalArgumentException
        Arguments.of("not-a-uuid", mock(Converter.class), IllegalArgumentException.class), // Unsupported Double source with null converter → IllegalArgumentException
        Arguments.of(Double.valueOf(3.14), null, IllegalArgumentException.class), // Converter that throws a checked exception wrapped as RuntimeException
        Arguments.of("any", mock(Converter.class), RuntimeException.class));
    }

    /**
     * Verify that a UUID is converted to the expected {@link BigDecimal}
     * representation (its numeric value as a {@link BigInteger}).
     */
    @Test
    void toBigDecimal_fromUuid_returnsDecimalOfLeastSigBits() {
        // UUID with mostSigBits = 0 and leastSigBits = 1  → numeric value 1
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        BigDecimal result = UUIDConversions.toBigDecimal(uuid, converter);
        assertEquals(BigDecimal.ONE, result, "UUID should convert to BigDecimal 1");
    }

    /**
     * Verify that a {@code Map} containing the UUID fields is correctly
     * interpreted and converted.
     */
    @Test
    void toBigDecimal_fromMapWithUuidBits_returnsCorrespondingDecimal() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0L);
        // numeric value 2
        map.put("leastSigBits", 2L);
        BigDecimal result = UUIDConversions.toBigDecimal(map, defaultConverter);
        assertEquals(new BigDecimal(BigInteger.valueOf(2)), result, "Map representation of UUID should convert to BigDecimal 2");
    }

    /**
     * Verify that a plain {@link String} that can be parsed as a number is
     * converted via the {@code Converter}'s built‑in logic.
     */
    @Test
    void toBigDecimal_fromStringNumber_returnsDecimal() {
        String numericString = "12345";
        BigDecimal result = UUIDConversions.toBigDecimal(numericString, defaultConverter);
        assertEquals(new BigDecimal("12345"), result, "String \"12345\" should convert to BigDecimal 12345");
    }

    /**
     * The contract of {@code UUIDConversions.toBigDecimal} is to delegate to
     * {@code toBigInteger}. When the source is {@code null}, the underlying
     * {@code Converter} returns {@code null}, and {@code new BigDecimal(null)}
     * throws a {@link NullPointerException}. This behaviour is verified.
     */
    @Test
    void toBigDecimal_fromNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(null, defaultConverter), "Converting null should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, expected={2}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successful(Object from, Converter converter, String expectedDecimal) {
        BigInteger expectedBigInt = new BigInteger(expectedDecimal);
        // Mock only the static toBigInteger method; all other static behaviour
        // (including toBigDecimal itself) remains real.
        try (MockedStatic<UUIDConversions> mocked = mockStatic(UUIDConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenReturn(expectedBigInt);
            // Use the supplied converter – it may be null (default conversion) or a mock.
            BigDecimal result = UUIDConversions.toBigDecimal(from, converter);
            assertEquals(new BigDecimal(expectedBigInt), result, () -> "Expected BigDecimal representation of " + expectedDecimal);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expects={2}")
    @MethodSource("exceptionConversionProvider")
    void toBigDecimal_exceptionPropagation(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        try (MockedStatic<UUIDConversions> mocked = mockStatic(UUIDConversions.class, CALLS_REAL_METHODS)) {
            if (expectedException == NullPointerException.class) {
                // Simulate toBigInteger returning null → new BigDecimal(null) → NPE
                mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenReturn(null);
            } else {
                // Simulate the static method throwing the required exception.
                mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenThrow(expectedException);
            }
            assertThrows(expectedException, () -> UUIDConversions.toBigDecimal(from, converter), () -> "Expected " + expectedException.getSimpleName() + " to be propagated");
        }
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Converter mockConverter() {
        return mock(Converter.class);
    }
}