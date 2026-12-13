package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

public class OffsetDateTimeConversions_toAtomicLong_3_SBTest {

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of an OffsetDateTime (no Converter needed)
        // -----------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        // Expected value – OffsetDateTimeConversions.toLong uses epoch‑millis for OffsetDateTime
        long expectedMillis = odt.toInstant().toEpochMilli();

        AtomicLong atomicFromOdt = OffsetDateTimeConversions.toAtomicLong(odt, null);
        assertNotNull("Resulting AtomicLong must not be null", atomicFromOdt);
        assertEquals("AtomicLong should contain the epoch‑millis of the OffsetDateTime",
                expectedMillis, atomicFromOdt.get());

        // -----------------------------------------------------------------
        // 2) Conversion of an arbitrary object using a mocked Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion contract for OffsetDateTimeConversions.toLong ultimately calls
        // converter.convert(from, Long.class) when the source type is not directly supported.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(555L);

        String dummyObject = "dummy";
        AtomicLong atomicFromDummy = OffsetDateTimeConversions.toAtomicLong(dummyObject, mockConverter);
        assertNotNull("Resulting AtomicLong must not be null", atomicFromDummy);
        assertEquals("AtomicLong should contain the value supplied by the mock Converter",
                555L, atomicFromDummy.get());

        // Verify that the mock was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummyObject, Long.class);
    }
}
