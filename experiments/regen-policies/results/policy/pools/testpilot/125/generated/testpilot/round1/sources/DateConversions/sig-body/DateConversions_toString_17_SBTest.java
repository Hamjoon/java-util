package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.Date;
import java.time.ZoneId;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class DateConversions_toString_17_SBTest {

    @Test
    public void testToString() {
        // Epoch date (1970‑01‑01T00:00:00.000Z)
        Date epoch = new Date(0L);

        // ----- UTC zone -----
        Converter converterUtc = mock(Converter.class);
        ConverterOptions optionsUtc = mock(ConverterOptions.class);
        when(converterUtc.getOptions()).thenReturn(optionsUtc);
        when(optionsUtc.getZoneId()).thenReturn(ZoneId.of("UTC"));

        String utcResult = DateConversions.toString(epoch, converterUtc);
        assertEquals("1970-01-01T00:00:00.000Z", utcResult);

        // ----- America/New_York zone (UTC‑05:00 at epoch) -----
        Converter converterNy = mock(Converter.class);
        ConverterOptions optionsNy = mock(ConverterOptions.class);
        when(converterNy.getOptions()).thenReturn(optionsNy);
        when(optionsNy.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        String nyResult = DateConversions.toString(epoch, converterNy);
        assertEquals("1969-12-31T19:00:00.000-05:00", nyResult);
    }
}
