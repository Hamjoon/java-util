package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class OffsetTimeConversions_toBigDecimal_7_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: an OffsetTime with a non‑zero offset and nanosecond component
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(2));
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act: invoke the conversion
        BigDecimal actual = OffsetTimeConversions.toBigDecimal(offsetTime, mockConverter);

        // Assert: the result must equal seconds + nanos/1_000_000_000 of the corresponding Instant
        // OffsetTime does not have a no‑arg toInstant(); we must supply the offset it carries.
        Instant instant = offsetTime.toInstant(offsetTime.getOffset());
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano())
                        .divide(BigDecimal.valueOf(1_000_000_000)));

        assertEquals("BigDecimal conversion of OffsetTime is incorrect", expected, actual);
    }
}
