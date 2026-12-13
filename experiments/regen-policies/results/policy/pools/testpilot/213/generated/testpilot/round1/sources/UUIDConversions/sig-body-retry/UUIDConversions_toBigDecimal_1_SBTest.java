package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

public class UUIDConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Mock a Converter – the implementation of UUIDConversions does not use it for the tested paths,
        // but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Verify conversion when the source object is a BigInteger.
        // The expected value is derived by first converting the BigInteger to a BigInteger
        // via the utility (which may apply UUID‑specific handling) and then constructing a
        // BigDecimal from that result. This mirrors the actual implementation of
        // UUIDConversions.toBigDecimal().
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expectedFromBigInt = new BigDecimal(UUIDConversions.toBigInteger(bi, mockConverter));
        BigDecimal actualFromBigInt = UUIDConversions.toBigDecimal(bi, mockConverter);
        assertEquals("BigDecimal conversion from BigInteger should match expected value",
                expectedFromBigInt, actualFromBigInt);

        // 2️⃣ Verify conversion when the source object is a UUID.
        // The expected value is derived by first converting the UUID to a BigInteger using the same
        // utility class, then constructing a BigDecimal from that BigInteger.
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        BigInteger uuidAsBigInt = UUIDConversions.toBigInteger(uuid, mockConverter);
        BigDecimal expectedFromUuid = new BigDecimal(uuidAsBigInt);
        BigDecimal actualFromUuid = UUIDConversions.toBigDecimal(uuid, mockConverter);
        assertEquals("BigDecimal conversion from UUID should match expected value",
                expectedFromUuid, actualFromUuid);
    }
}
