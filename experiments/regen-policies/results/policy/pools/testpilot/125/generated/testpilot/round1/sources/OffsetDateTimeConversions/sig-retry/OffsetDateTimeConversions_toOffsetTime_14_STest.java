package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toOffsetTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toOffsetTime_14_STest {

    @Test
    public void testToOffsetTime_directConversionFromOffsetDateTime() {
        // -----------------------------------------------------------------
        // 1) Direct conversion: when the source object is an OffsetDateTime
        //    the method should return the corresponding OffsetTime.
        // -----------------------------------------------------------------
        OffsetDateTime source = OffsetDateTime.of(2022, 5, 15,
                                                12, 34, 56, 0,
                                                ZoneOffset.ofHours(3));
        OffsetTime expected = source.toOffsetTime();

        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime result = OffsetDateTimeConversions.toOffsetTime(source, mockConverter);

        assertThat("OffsetDateTime should be converted to its OffsetTime representation",
                   result, equalTo(expected));

        // No delegation to the supplied Converter should have happened.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToOffsetTime_delegatesToConverterForUnsupportedType() {
        // -----------------------------------------------------------------
        // 2) Delegation to the supplied Converter for an unsupported type.
        //    The mock converter is programmed to return a known OffsetTime
        //    when asked to convert the string "needsConversion".
        // -----------------------------------------------------------------
        String source = "needsConversion";
        OffsetTime expectedFromConverter = OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5));

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, OffsetTime.class))
               .thenReturn(expectedFromConverter);

        OffsetTime result = OffsetDateTimeConversions.toOffsetTime(source, mockConverter);

        assertThat("When source is not directly convertible, the method should delegate to the Converter",
                   result, equalTo(expectedFromConverter));

        // Verify that the mock was indeed invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, OffsetTime.class);
    }
}
