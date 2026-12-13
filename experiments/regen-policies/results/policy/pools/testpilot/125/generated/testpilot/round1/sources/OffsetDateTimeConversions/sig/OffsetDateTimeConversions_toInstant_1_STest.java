package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of an OffsetDateTime – the Converter must NOT be used.
        // -----------------------------------------------------------------
        Converter directConverter = Mockito.mock(Converter.class);
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Instant expectedInstantFromOdt = odt.toInstant();

        Instant actualInstantFromOdt = OffsetDateTimeConversions.toInstant(odt, directConverter);
        assertEquals("Instant derived from OffsetDateTime should match", expectedInstantFromOdt, actualInstantFromOdt);
        // Verify that the mock Converter was never consulted for a supported type.
        Mockito.verifyZeroInteractions(directConverter);

        // -----------------------------------------------------------------
        // 2. Delegation to the supplied Converter for an unsupported type (CompactMap).
        // -----------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        CompactMap map = new CompactMap();               // any object that is NOT an OffsetDateTime
        Instant expectedInstantFromMap = Instant.now(); // value the mock will return

        // Configure the mock to return the expected Instant when asked to convert the map.
        Mockito.when(delegatingConverter.convert(map, Instant.class)).thenReturn(expectedInstantFromMap);

        Instant actualInstantFromMap = OffsetDateTimeConversions.toInstant(map, delegatingConverter);
        assertSame("Instant should be the one returned by the delegating Converter", expectedInstantFromMap, actualInstantFromMap);
        // Verify that the Converter was invoked exactly once with the correct arguments.
        Mockito.verify(delegatingConverter).convert(map, Instant.class);
    }
}
