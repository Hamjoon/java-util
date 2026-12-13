package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toBigDecimal(Object, Converter)}.
 */
public class UUIDConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // ------------------------------------------------------------
        // 1) When the source object is a UUID we expect a deterministic
        //    BigDecimal that represents the unsigned 128‑bit integer value
        //    of the UUID (most‑significant bits followed by least‑significant bits).
        // ------------------------------------------------------------
        UUID uuid = new UUID(0x1234567890ABCDEFL, 0x0FEDCBA987654321L);

        // Build the expected 16‑byte array (big‑endian) from the two longs.
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        byte[] uuidBytes = buffer.array();

        // Convert the unsigned 128‑bit integer to a BigDecimal.
        BigInteger unsignedInt = new BigInteger(1, uuidBytes);
        BigDecimal expectedFromUuid = new BigDecimal(unsignedInt);

        // Call the method under test with a null converter (not needed for UUID).
        BigDecimal actualFromUuid = UUIDConversions.toBigDecimal(uuid, null);
        assertEquals("Conversion of UUID to BigDecimal failed", expectedFromUuid, actualFromUuid);

        // ------------------------------------------------------------
        // 2) When the source object is NOT a UUID the supplied Converter
        //    should be delegated to.  We verify that delegation occurs and
        //    that the returned value is the one supplied by the mock.
        // ------------------------------------------------------------
        // Use a type that the conversion logic does NOT handle directly
        // (e.g., Integer) to force delegation to the provided Converter.
        Integer nonUuid = 12345;
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal mockedResult = new BigDecimal("42.0");

        // The real library uses Converter.convert(Object, Class<T>) – we mock that signature.
        Mockito.when(mockConverter.convert(Mockito.eq(nonUuid), Mockito.eq(BigDecimal.class)))
               .thenReturn(mockedResult);

        BigDecimal actualFromNonUuid = UUIDConversions.toBigDecimal(nonUuid, mockConverter);
        assertSame("Converter should be delegated for non‑UUID values", mockedResult, actualFromNonUuid);

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(nonUuid), Mockito.eq(BigDecimal.class));
    }
}
