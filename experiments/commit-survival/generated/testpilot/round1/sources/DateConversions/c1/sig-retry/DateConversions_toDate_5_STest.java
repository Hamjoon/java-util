package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toDate(Object, Converter)}.
 */
public class DateConversions_toDate_5_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // Scenario 1: the source object is NOT a Date – the supplied
        // Converter should be invoked and its result returned.
        // -----------------------------------------------------------------
        Date expectedFromConverter = new Date(123_456_789L);
        String nonDateInput = "some non‑date value";

        // Converter is a raw type in the library, so we mock it without generics.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(nonDateInput), Mockito.eq(Date.class)))
               .thenReturn(expectedFromConverter);

        Date resultFromConverter = DateConversions.toDate(nonDateInput, mockConverter);
        assertThat("Result should be the Date supplied by the mock Converter",
                resultFromConverter, is(expectedFromConverter));

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(nonDateInput), Mockito.eq(Date.class));

        // -----------------------------------------------------------------
        // Scenario 2: the source object is already a Date – the method should
        // return it unchanged and must NOT call the Converter.
        // -----------------------------------------------------------------
        Mockito.reset(mockConverter); // clear previous interactions

        Date alreadyADate = new Date(987_654_321L);
        Date resultWhenAlreadyDate = DateConversions.toDate(alreadyADate, mockConverter);
        assertThat("When the input is already a Date, the same instance should be returned",
                resultWhenAlreadyDate, is(alreadyADate));

        // No interaction with the mock Converter should have occurred.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
