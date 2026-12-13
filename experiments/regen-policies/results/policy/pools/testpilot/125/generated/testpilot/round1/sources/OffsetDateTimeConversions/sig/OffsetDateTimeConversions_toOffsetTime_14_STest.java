package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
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
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // 1) Direct pass‑through: when the source object is already an
        //    OffsetTime the method should return it unchanged.
        // -----------------------------------------------------------------
        OffsetTime original = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(3));
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime resultDirect = OffsetDateTimeConversions.toOffsetTime(original, mockConverter);
        assertThat("Direct OffsetTime should be returned unchanged", resultDirect, equalTo(original));

        // -----------------------------------------------------------------
        // 2) Delegation to the supplied Converter for an unsupported type.
        //    The mock converter is programmed to return a known OffsetTime
        //    when asked to convert the string "needsConversion".
        // -----------------------------------------------------------------
        String source = "needsConversion";
        OffsetTime expectedFromConverter = OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5));

        // Configure the mock: when convert is called with the source string and
        // the target class OffsetTime, return the expected value.
        Mockito.when(mockConverter.convert(source, OffsetTime.class))
               .thenReturn(expectedFromConverter);

        OffsetTime resultViaConverter = OffsetDateTimeConversions.toOffsetTime(source, mockConverter);
        assertThat("When source is not directly convertible, the method should delegate to the Converter",
                   resultViaConverter, equalTo(expectedFromConverter));

        // Verify that the mock was indeed invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, OffsetTime.class);
    }
}
