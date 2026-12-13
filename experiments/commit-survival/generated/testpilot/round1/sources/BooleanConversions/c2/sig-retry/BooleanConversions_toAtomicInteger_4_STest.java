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
 *
 * The {@code BooleanConversions.toAtomicInteger} method only handles {@code Boolean}
 * values directly. All other source types are delegated to the supplied {@link Converter}.
 * This test therefore verifies:
 * <ul>
 *   <li>Direct conversion of {@code Boolean.TRUE} and {@code Boolean.FALSE}.</li>
 *   <li>Delegation for {@code Integer}, {@code String}, and an arbitrary unsupported type.</li>
 *   <li>Null handling.</li>
 * </ul>
 */
public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        /* -------------------------------------------------
         * 1. Direct Boolean conversion – no Converter needed
         * ------------------------------------------------- */
        AtomicInteger trueResult = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull(trueResult);
        assertThat(trueResult.get(), is(1));

        AtomicInteger falseResult = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull(falseResult);
        assertThat(falseResult.get(), is(0));

        /* -------------------------------------------------
         * 2. Delegated conversion for non‑Boolean values
         * ------------------------------------------------- */
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer → AtomicInteger
        Integer intSource = Integer.valueOf(42);
        AtomicInteger intExpected = new AtomicInteger(42);
        Mockito.when(mockConverter.convert(intSource, AtomicInteger.class))
               .thenReturn(intExpected);

        // String → AtomicInteger (parsable integer)
        String strSource = "123";
        AtomicInteger strExpected = new AtomicInteger(123);
        Mockito.when(mockConverter.convert(strSource, AtomicInteger.class))
               .thenReturn(strExpected);

        // Unsupported type – we already test this later, but set it up now as well
        Object unknown = new Object();
        AtomicInteger unknownExpected = new AtomicInteger(99);
        Mockito.when(mockConverter.convert(unknown, AtomicInteger.class))
               .thenReturn(unknownExpected);

        // Verify delegation works for Integer
        AtomicInteger intResult = BooleanConversions.toAtomicInteger(intSource, mockConverter);
        assertSame("Integer source should be delegated to the Converter", intExpected, intResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(intSource, AtomicInteger.class);

        // Verify delegation works for String
        AtomicInteger strResult = BooleanConversions.toAtomicInteger(strSource, mockConverter);
        assertSame("String source should be delegated to the Converter", strExpected, strResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(strSource, AtomicInteger.class);

        /* -------------------------------------------------
         * 3. Null handling – should return null regardless of Converter
         * ------------------------------------------------- */
        AtomicInteger nullResult = BooleanConversions.toAtomicInteger(null, mockConverter);
        assertNull(nullResult);
        // No conversion should be attempted for null
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.isNull(), Mockito.any());

        /* -------------------------------------------------
         * 4. Delegation for an unsupported type (already set up above)
         * ------------------------------------------------- */
        AtomicInteger convResult = BooleanConversions.toAtomicInteger(unknown, mockConverter);
        assertSame("Result should be the instance returned by the Converter", unknownExpected, convResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknown, AtomicInteger.class);
    }
}
