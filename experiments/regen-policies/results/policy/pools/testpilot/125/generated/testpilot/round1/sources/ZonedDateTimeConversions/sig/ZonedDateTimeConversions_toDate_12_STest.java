package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDate_12_STest {

    @Test
    public void testToDate() {
        // -------------------------------------------------
        // 1) When the source object is a ZonedDateTime the method
        //    must convert it directly to a java.util.Date without
        //    delegating to the supplied Converter.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Date expected = Date.from(zdt.toInstant());

        Date actual = ZonedDateTimeConversions.toDate(zdt, mockConverter);
        assertThat("ZonedDateTime should be converted to the correct Date", actual, is(equalTo(expected)));

        // No interaction with the mock Converter is expected.
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 2) When the source object is NOT a ZonedDateTime the method
        //    must delegate to the supplied Converter.
        // -------------------------------------------------
        String nonZdt = "2023-05-10T12:30:45Z";
        Date delegatedResult = new Date(1_600_000_000_000L); // arbitrary epoch millis
        Mockito.when(mockConverter.convert(nonZdt, Date.class)).thenReturn(delegatedResult);

        Date delegatedActual = ZonedDateTimeConversions.toDate(nonZdt, mockConverter);
        assertThat("Non‑ZonedDateTime should be delegated to the Converter", delegatedActual, is(sameInstance(delegatedResult)));

        // Verify that the Converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(nonZdt, Date.class);
    }
}
