package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // 1️⃣ Direct pass‑through of a LocalDateTime – the method should simply return the same instance.
        LocalDateTime originalLdt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        LocalDateTime resultFromLdt = LocalDateConversions.toLocalDateTime(originalLdt, null);
        assertSame("When a LocalDateTime is supplied the same instance should be returned", originalLdt, resultFromLdt);

        // 2️⃣ Conversion from a java.util.Date using a mocked Converter.
        //    The mock will be asked to convert the Date to a ZonedDateTime; we return the expected value.
        Date date = Date.from(originalLdt.atZone(ZoneId.systemDefault()).toInstant());

        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        ZonedDateTime expectedZdt = originalLdt.atZone(ZoneId.systemDefault());

        // Stub the converter so that a request to convert the Date to ZonedDateTime yields the expected ZonedDateTime.
        when(mockConverter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Invoke the method under test.
        LocalDateTime resultFromDate = LocalDateConversions.toLocalDateTime(date, mockConverter);

        // Verify that the conversion produced the correct LocalDateTime.
        assertEquals("Converted LocalDateTime should match the original value", originalLdt, resultFromDate);

        // Verify that the mock was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq(date), eq(ZonedDateTime.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
