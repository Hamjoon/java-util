package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convert2AtomicInteger_35_SDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // null should produce an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull(fromNull);
        assertThat(fromNull.get(), Matchers.is(0));

        // Integer input
        assertThat(Converter.convert2AtomicInteger(5).get(), Matchers.is(5));

        // Long input (should be narrowed to int)
        assertThat(Converter.convert2AtomicInteger(123L).get(), Matchers.is(123));

        // String numeric input
        assertThat(Converter.convert2AtomicInteger("42").get(), Matchers.is(42));

        // Boolean true -> 1, false -> 0
        assertThat(Converter.convert2AtomicInteger(Boolean.TRUE).get(), Matchers.is(1));
        assertThat(Converter.convert2AtomicInteger(Boolean.FALSE).get(), Matchers.is(0));

        // Passing an existing AtomicInteger should return the same instance
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger result = Converter.convert2AtomicInteger(original);
        assertSame("Converter should return the same AtomicInteger instance when given one", original, result);
        assertThat(result.get(), Matchers.is(7));
    }
}
