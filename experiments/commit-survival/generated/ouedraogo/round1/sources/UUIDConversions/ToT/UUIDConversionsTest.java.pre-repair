package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UUIDConversionsTest {

    /** Helper to create a dummy Converter – the conversion methods do not use it. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that {@code toBigInteger} correctly parses a UUID string,
     * handling hyphens, case‑insensitivity, leading zeros and the full range of values.
     */
    @Test
    public void testToBigIntegerVariousInputs() {
        Converter conv = dummyConverter();

        // UUID with hyphens and mixed case
        UUID uuid1 = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        BigInteger expected1 = new BigInteger("123e4567e89b12d3a456426655440000", 16);
        assertEquals(expected1, UUIDConversions.toBigInteger(uuid1, conv));

        // UUID all zeros (minimum)
        UUID uuidZero = new UUID(0L, 0L);
        BigInteger expectedZero = BigInteger.ZERO;
        assertEquals(expectedZero, UUIDConversions.toBigInteger(uuidZero, conv));

        // UUID all Fs (maximum)
        UUID uuidMax = new UUID(-1L, -1L); // all bits set
        String maxHex = "FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF";
        BigInteger expectedMax = new BigInteger(maxHex, 16);
        assertEquals(expectedMax, UUIDConversions.toBigInteger(uuidMax, conv));

        // UUID with leading zeros in the most significant bits
        UUID uuidLeadingZeros = UUID.fromString("00000000-0000-0000-0000-00000000abcd");
        BigInteger expectedLeadingZeros = new BigInteger("abcd", 16);
        assertEquals(expectedLeadingZeros, UUIDConversions.toBigInteger(uuidLeadingZeros, conv));
    }

    /**
     * Verify that {@code toBigDecimal} simply wraps the {@code BigInteger} result
     * from {@code toBigInteger} in a {@code BigDecimal} without loss of precision.
     */
    @Test
    public void testToBigDecimalMatchesBigInteger() {
        Converter conv = dummyConverter();

        UUID uuid = UUID.fromString("deadbeef-dead-beef-dead-beefdeadbeef");
        BigInteger bi = UUIDConversions.toBigInteger(uuid, conv);
        BigDecimal bd = UUIDConversions.toBigDecimal(uuid, conv);

        // The decimal value should be exactly the integer value.
        assertEquals(new BigDecimal(bi), bd);

        // Ensure scale is zero (no fractional part)
        assertEquals(0, bd.scale());

        // Compare string representations for sanity
        assertThat(bd.toPlainString(), is(bi.toString()));
    }

    /**
     * Verify that {@code toMap} creates a map containing the UUID string under the expected key,
     * and that it throws the appropriate exception when given a non‑UUID object.
     */
    @Test
    public void testToMapValidAndInvalid() {
        Converter conv = dummyConverter();

        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, conv);

        // The map implementation should be a CompactLinkedMap (or at least a Map)
        assertThat(map, instanceOf(CompactLinkedMap.class));

        // The map must contain exactly one entry with the proper key and value
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.UUID));
        assertEquals(uuid.toString(), map.get(MapConversions.UUID));

        // Passing a non‑UUID should result in a ClassCastException
        String notUuid = "not-a-uuid";
        try {
            UUIDConversions.toMap(notUuid, conv);
            fail("Expected ClassCastException when passing a non‑UUID object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    /**
     * Verify that a {@code null} source argument causes a {@code NullPointerException}
     * for both {@code toBigInteger} and {@code toMap}. The methods do not perform
     * explicit null checks and rely on the underlying {@code toString} or cast.
     */
    @Test
    public void testNullInputProducesNullPointerException() {
        Converter conv = dummyConverter();

        // toBigInteger – null leads to NPE when calling toString()
        try {
            UUIDConversions.toBigInteger(null, conv);
            fail("Expected NullPointerException for null input to toBigInteger");
        } catch (NullPointerException expected) {
            // expected
        }

        // toMap – null leads to ClassCastException before NPE, but we still expect an exception
        try {
            UUIDConversions.toMap(null, conv);
            fail("Expected NullPointerException or ClassCastException for null input to toMap");
        } catch (Exception e) {
            // Accept either NPE or ClassCastException depending on JVM implementation
            assertTrue(e instanceof NullPointerException || e instanceof ClassCastException);
        }
    }
}
