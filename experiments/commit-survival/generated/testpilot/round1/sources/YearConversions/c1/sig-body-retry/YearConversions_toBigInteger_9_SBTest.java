package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class YearConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a mock Converter that pretends to convert the String "2022" to a Year instance
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("2022"), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2022));

        // Act: invoke the method under test
        BigInteger result = YearConversions.toBigInteger("2022", mockConverter);

        // Assert: the result should be a BigInteger representation of the Year value 2022
        assertThat(result, is(equalTo(BigInteger.valueOf(2022L))));

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("2022"), Mockito.eq(Year.class));
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
