package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct Boolean conversion
        AtomicInteger trueResult = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull(trueResult);
        assertThat(trueResult.get(), is(1));

        AtomicInteger falseResult = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull(falseResult);
        assertThat(falseResult.get(), is(0));

        // 2. Numeric conversion (Integer)
        AtomicInteger intResult = BooleanConversions.toAtomicInteger(Integer.valueOf(42), null);
        assertNotNull(intResult);
        assertThat(intResult.get(), is(42));

        // 3. String conversion (parsable integer)
        AtomicInteger stringResult = BooleanConversions.toAtomicInteger("123", null);
        assertNotNull(stringResult);
        assertThat(stringResult.get(), is(123));

        // 4. Null handling – should return null
        AtomicInteger nullResult = BooleanConversions.toAtomicInteger(null, null);
        assertNull(nullResult);

        // 5. Delegation to Converter for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        AtomicInteger delegated = new AtomicInteger(99);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(AtomicInteger.class)))
               .thenReturn(delegated);

        AtomicInteger convResult = BooleanConversions.toAtomicInteger(unknown, mockConverter);
        assertSame("Result should be the instance returned by the Converter", delegated, convResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(AtomicInteger.class));
    }
}
