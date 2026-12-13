package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.mockito.Mockito;

public class BigDecimalConversions_toUUID_15_SBTest {

    @Test
    public void testToUUID() {
        // Arrange – a mock Converter (not used by the current implementation)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Test conversion of BigDecimal.ZERO → UUID(0,0)
        UUID zeroUuid = BigDecimalConversions.toUUID(BigDecimal.ZERO, mockConverter);
        assertEquals(new UUID(0L, 0L), zeroUuid);

        // 2️⃣ Test conversion of a BigDecimal representing the integer value 1
        //    Expected UUID: most‑significant bits = 0, least‑significant bits = 1
        UUID expectedOneUuid = new UUID(0L, 1L);
        BigDecimal oneDecimal = new BigDecimal(1);
        UUID oneUuid = BigDecimalConversions.toUUID(oneDecimal, mockConverter);
        assertEquals(expectedOneUuid, oneUuid);
    }
}
