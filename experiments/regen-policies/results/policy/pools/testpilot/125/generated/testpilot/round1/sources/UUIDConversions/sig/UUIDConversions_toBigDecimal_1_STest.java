package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        // ----- 1. UUID → BigDecimal conversion (converter must NOT be invoked) -----
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Build the expected BigDecimal the same way the implementation is expected to do it:
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        BigInteger expectedInt = new BigInteger(1, buffer.array()); // unsigned 128‑bit integer
        BigDecimal expectedDecimal = new BigDecimal(expectedInt);

        // Mock a Converter – it should never be called for a UUID input
        Converter mockConverter = Mockito.mock(Converter.class);

        BigDecimal resultFromUuid = UUIDConversions.toBigDecimal(uuid, mockConverter);
        assertThat("UUID should be converted to the correct BigDecimal", resultFromUuid, is(expectedDecimal));
        // verify no interaction with the mock
        Mockito.verifyZeroInteractions(mockConverter);

        // ----- 2. Non‑UUID input should be delegated to the Converter -----
        String source = "98765.4321";
        BigDecimal delegatedResult = new BigDecimal(source);
        // Configure the mock to return the delegatedResult when asked to convert to BigDecimal
        Mockito.when(mockConverter.convert(BigDecimal.class, source)).thenReturn(delegatedResult);

        BigDecimal resultFromString = UUIDConversions.toBigDecimal(source, mockConverter);
        assertThat("Non‑UUID input should be delegated to the converter", resultFromString, is(delegatedResult));
        // verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(BigDecimal.class, source);
    }
}
