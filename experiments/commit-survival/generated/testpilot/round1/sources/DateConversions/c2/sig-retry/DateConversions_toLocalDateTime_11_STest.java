package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Collections;
import java.util.Date;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link DateConversions#toLocalDateTime(Object, Converter)}.
 */
public class DateConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // --------------------------------------------------------------------
        // 1) Convert a java.util.Date to LocalDateTime using the system default zone.
        // --------------------------------------------------------------------
        long epochMilli = 1_622_548_800_000L; // 2021‑06‑01T12:00:00Z
        Date javaDate = new Date(epochMilli);
        // Expected result: the same instant expressed as a LocalDateTime in the default zone.
        LocalDateTime expectedFromDate = Instant.ofEpochMilli(epochMilli)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDateTime();

        // The method may still call converter.getOptions(), so provide a harmless mock.
        Converter mockConverterForDate = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForDate.getOptions()).thenReturn(Collections.emptyMap());

        LocalDateTime resultFromDate = DateConversions.toLocalDateTime(javaDate, mockConverterForDate);
        assertEquals("Conversion from java.util.Date failed", expectedFromDate, resultFromDate);

        // Verify that the mock converter was *not* used for the Date conversion.
        Mockito.verify(mockConverterForDate, Mockito.never())
               .convert(eq(javaDate), eq(LocalDateTime.class));

        // --------------------------------------------------------------------
        // 2) Convert a custom object via a mocked Converter.
        // --------------------------------------------------------------------
        // Dummy class that DateConversions does not recognise.
        class Dummy {}

        Dummy dummy = new Dummy();
        LocalDateTime expectedFromDummy = LocalDateTime.of(2022, 12, 31, 23, 59, 58);

        // Mock a Converter that knows how to turn Dummy into a LocalDateTime.
        Converter mockConverterForDummy = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForDummy.getOptions()).thenReturn(Collections.emptyMap());
        Mockito.when(mockConverterForDummy.convert(eq(dummy), eq(LocalDateTime.class)))
               .thenReturn(expectedFromDummy);

        // The method should delegate to the Converter for unknown types.
        LocalDateTime resultFromDummy = DateConversions.toLocalDateTime(dummy, mockConverterForDummy);
        assertEquals("Conversion via Converter failed", expectedFromDummy, resultFromDummy);

        // Verify that the mock was indeed invoked exactly once.
        Mockito.verify(mockConverterForDummy, Mockito.times(1))
               .convert(eq(dummy), eq(LocalDateTime.class));
    }
}
