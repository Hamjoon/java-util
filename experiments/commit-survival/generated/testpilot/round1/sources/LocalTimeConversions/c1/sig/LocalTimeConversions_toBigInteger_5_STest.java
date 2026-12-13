package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that will be used for non‑LocalTime inputs
        @SuppressWarnings("unchecked")
        Converter<BigInteger> mockConverter = Mockito.mock(Converter.class);
        BigInteger fallbackResult = new BigInteger("12345");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(fallbackResult);

        // ---- Case 1: input is a LocalTime ------------------------------------
        LocalTime lt = LocalTime.of(1, 2, 3, 4_000_000); // 01:02:03.004
        BigInteger expectedFromLocalTime = BigInteger.valueOf(lt.toNanoOfDay());

        BigInteger actualFromLocalTime = LocalTimeConversions.toBigInteger(lt, mockConverter);
        assertThat("LocalTime should be converted to its nanoseconds‑of‑day as BigInteger",
                actualFromLocalTime, is(equalTo(expectedFromLocalTime)));

        // The converter must NOT be invoked for a LocalTime argument
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(BigInteger.class));

        // ---- Case 2: input is NOT a LocalTime --------------------------------
        String nonLocalTime = "some string";
        BigInteger actualFromOther = LocalTimeConversions.toBigInteger(nonLocalTime, mockConverter);
        assertThat("Non‑LocalTime input should be delegated to the Converter",
                actualFromOther, is(equalTo(fallbackResult)));

        // The converter should have been called exactly once with the non‑LocalTime value
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonLocalTime, BigInteger.class);
    }
}
