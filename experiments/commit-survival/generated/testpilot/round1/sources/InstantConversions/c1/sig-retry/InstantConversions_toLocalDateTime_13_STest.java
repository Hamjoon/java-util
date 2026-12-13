package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from java.time.Instant to LocalDateTime
        // -----------------------------------------------------------------
        Instant instant = Instant.now();
        LocalDateTime expectedFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        // a dummy converter – it should never be invoked for a supported type
        Converter dummyConverter = mock(Converter.class);
        // stub the options so that InstantConversions can obtain a ZoneId
        ConverterOptions dummyOptions = mock(ConverterOptions.class);
        when(dummyOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(dummyConverter.getOptions()).thenReturn(dummyOptions);

        LocalDateTime actualFromInstant = InstantConversions.toLocalDateTime(instant, dummyConverter);

        assertEquals("Instant should be converted to the same LocalDateTime in the system default zone",
                expectedFromInstant, actualFromInstant);
        // verify that the dummy converter was not used
        verifyNoInteractions(dummyConverter);

        // -----------------------------------------------------------------
        // 2) Fallback conversion when the source type is not natively supported
        // -----------------------------------------------------------------
        Object unknownSource = new Object(); // a type that InstantConversions does not handle
        LocalDateTime expectedFromUnknown = LocalDateTime.of(2000, 1, 1, 0, 0);

        Converter mockConverter = mock(Converter.class);
        // stub options for the fallback path as well (the method may still query it)
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        when(mockConverter.convert(same(unknownSource), eq(LocalDateTime.class)))
                .thenReturn(expectedFromUnknown);

        LocalDateTime actualFromUnknown = InstantConversions.toLocalDateTime(unknownSource, mockConverter);

        assertEquals("When the source type is unknown, the provided Converter should be used",
                expectedFromUnknown, actualFromUnknown);
        verify(mockConverter, times(1)).convert(same(unknownSource), eq(LocalDateTime.class));
    }
}
