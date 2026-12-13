package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public final class UUIDConversionsTest {

    // Helper to create a fresh Converter – required by the static methods even though it is unused.
    private static Converter newConverter() {
        // ConverterOptions is part of the public API; it has a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToBigIntegerConversion() {
        // Use a well‑known UUID value so that the expected hexadecimal representation is deterministic.
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        String hexWithoutHyphens = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hexWithoutHyphens, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, newConverter());

        assertEquals("BigInteger conversion from UUID string is incorrect", expected, actual);
    }

    @Test
    public void testToBigIntegerWithCustomToStringObject() {
        // An object whose toString() returns a UUID‑like string (including hyphens).
        Object custom = new Object() {
            @Override
            public String toString() {
                return "f81d4fae-7dec-11d0-a765-00a0c91e6bf6";
            }
        };

        String hex = custom.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        BigInteger actual = UUIDConversions.toBigInteger(custom, newConverter());

        assertEquals("Conversion should work with any object providing a UUID‑style string", expected, actual);
    }

    @Test
    public void testToBigDecimalConversion() {
        UUID uuid = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        // The expected BigDecimal is simply the BigInteger derived from the hex representation.
        BigInteger bigInt = new BigInteger(uuid.toString().replace("-", ""), 16);
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, newConverter());

        assertEquals("BigDecimal conversion should match the BigInteger derived value", 0, expected.compareTo(actual));
    }

    @Test
    public void testToMapReturnsCorrectStructure() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, newConverter());

        // Verify the concrete implementation type.
        assertTrue("Returned map should be an instance of CompactLinkedMap",
                map instanceof CompactLinkedMap);

        // The map must contain exactly one entry whose value equals the UUID string.
        assertThat("Map should contain exactly one entry", map.entrySet(), hasSize(1));

        // Extract the sole entry.
        Map.Entry<String, Object> entry = map.entrySet().iterator().next();

        // The value must be the UUID's canonical string representation.
        assertEquals("Map value must be the UUID string", uuid.toString(), entry.getValue());

        // The key is defined in MapConversions.UUID; we cannot reference it directly,
        // but we can assert that the key is a non‑null, non‑empty string.
        assertThat("Map key should be a non‑empty string", entry.getKey(), allOf(notNullValue(), not(isEmptyOrNullString())));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidInputThrowsException() {
        // Pass an object that is not a UUID – the method casts directly and should throw.
        String notAUuid = "this is not a UUID";
        UUIDConversions.toMap(notAUuid, newConverter());
    }

    @Test
    public void testToMapWithNullUuidThrowsNullPointerException() {
        // The method casts the argument to UUID; a null argument results in NPE when invoking toString().
        try {
            UUIDConversions.toMap(null, newConverter());
            fail("Expected NullPointerException when passing null to toMap");
        } catch (NullPointerException expected) {
            // Expected path – test passes.
        }
    }
}
