package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from java.time.Instant – the method should
        //    return a java.util.Date with the same epoch millisecond value
        //    and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant nowInstant = Instant.now();
        Date dateFromInstant = InstantConversions.toDate(nowInstant, mockConverter);
        assertEquals(Date.from(nowInstant), dateFromInstant);
        // No interaction with the mock – conversion handled internally.
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Fallback conversion – when the source object type is not
        //    recognised, the method should delegate to the Converter.
        // -----------------------------------------------------------------
        String source = "2023-01-01T00:00:00Z";
        Date expectedDate = new Date(123456789L);
        Mockito.when(mockConverter.convert(source, Date.class)).thenReturn(expectedDate);

        Date result = InstantConversions.toDate(source, mockConverter);
        assertSame("Converter should be used for unknown types", expectedDate, result);
        Mockito.verify(mockConverter).convert(source, Date.class);
    }
}
