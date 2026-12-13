package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // Helper to create a Converter – the ConverterOptions class is part of the library.
    // It has a public no‑arg constructor (as required by the public API), so we can safely
    // instantiate it directly.
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that {@code UUIDConversions.toBigInteger} removes hyphens from the
     * string representation of a {@link UUID} and interprets the remaining hex
     * digits as a base‑16 number.
     */
    @Test
    public void testToBigIntegerFromUuidString() {
        Converter converter = newConverter();

        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Expected hex string (no hyphens)
        String expectedHex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, converter);
        assertEquals("BigInteger conversion should match expected hex value", expected, actual);
    }

    /**
     * The same conversion, but using an object whose {@code toString()} returns
     * an upper‑case hex string. The method should be case‑insensitive because
     * {@link BigInteger} accepts both.
     */
    @Test
    public void testToBigIntegerFromUpperCaseString() {
        Converter converter = newConverter();

        // Upper‑case representation of the same UUID
        String upperCase = "123E4567-E89B-12D3-A456-426655440000";
        BigInteger expected = new BigInteger(upperCase.replace("-", ""), 16);

        BigInteger actual = UUIDConversions.toBigInteger(upperCase, converter);
        assertEquals("Conversion must handle upper‑case hex digits", expected, actual);
    }

    /**
     * Verify that {@code UUIDConversions.toBigDecimal} simply wraps the
     * {@code BigInteger} result in a {@link BigDecimal}.
     */
    @Test
    public void testToBigDecimal() {
        Converter converter = newConverter();

        UUID uuid = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        BigInteger bi = UUIDConversions.toBigInteger(uuid, converter);
        BigDecimal expected = new BigDecimal(bi);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, converter);
        assertEquals("BigDecimal conversion should equal new BigDecimal(BigInteger)", expected, actual);
    }

    /**
     * The {@code toMap} method should return a {@link CompactMap} containing a
     * single entry whose key is the constant defined in {@code MapConversions}
     * (the library uses the literal string \"uuid\") and whose value is the
     * UUID's string representation.
     */
    @Test
    public void testToMapReturnsCorrectEntry() {
        Converter converter = newConverter();

        UUID uuid = UUID.randomUUID();
        Map<String, Object> result = UUIDConversions.toMap(uuid, converter);

        // The map must be a CompactMap (the builder creates that concrete type)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // Expected key – the library defines this constant as "uuid"
        String expectedKey = "uuid";

        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the expected key", result.containsKey(expectedKey));
        assertEquals("Value must be the UUID's string representation",
                uuid.toString(), result.get(expectedKey));
    }

    /**
     * Passing a non‑UUID object to {@code toMap} must result in a {@link
     * ClassCastException} because the implementation casts the argument to
     * {@link UUID} without checks.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceThrows() {
        Converter converter = newConverter();

        // Any object that is not a UUID – a simple String will do.
        String notAUuid = "not-a-uuid";
        UUIDConversions.toMap(notAUuid, converter);
    }

    /**
     * Edge case: converting a {@code null} reference. All three methods assume a
     * non‑null argument (they call {@code toString()} or cast). The expected
     * behaviour is a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullArgument() {
        Converter converter = newConverter();
        UUIDConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullArgument() {
        Converter converter = newConverter();
        UUIDConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullArgument() {
        Converter converter = newConverter();
        UUIDConversions.toMap(null, converter);
    }
}
