package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /*** 1. Null source object – expect NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void toAtomicLong_nullFrom_throwsNPE() {
        AtomicLongConversions.toAtomicLong(null, null);
    }

    /*** 2. Source object of wrong type – expect ClassCastException ***/
    @Test(expected = ClassCastException.class)
    public void toAtomicLong_wrongType_throwsClassCastException() {
        AtomicLongConversions.toAtomicLong("not an atomic long", null);
    }

    /*** 3. Normal conversion – value is copied and new instance is created ***/
    @Test
    public void toAtomicLong_copiesValue_correctly() {
        AtomicLong src = new AtomicLong(123L);
        AtomicLong dst = AtomicLongConversions.toAtomicLong(src, null);
        assertEquals(123L, dst.get());
        assertNotSame("Returned AtomicLong must be a new instance", src, dst);
    }

    /*** 4. Extreme long values – MAX_VALUE and MIN_VALUE ***/
    @Test
    public void toAtomicLong_extremeValues_arePreserved() {
        AtomicLong srcMax = new AtomicLong(Long.MAX_VALUE);
        AtomicLong dstMax = AtomicLongConversions.toAtomicLong(srcMax, null);
        assertEquals(Long.MAX_VALUE, dstMax.get());

        AtomicLong srcMin = new AtomicLong(Long.MIN_VALUE);
        AtomicLong dstMin = AtomicLongConversions.toAtomicLong(srcMin, null);
        assertEquals(Long.MIN_VALUE, dstMin.get());
    }

    /*** 5. Independence – mutating the original after conversion must not affect the result ***/
    @Test
    public void toAtomicLong_resultIsIndependentFromSource() {
        AtomicLong src = new AtomicLong(10L);
        AtomicLong dst = AtomicLongConversions.toAtomicLong(src, null);
        src.set(20L);               // modify source after conversion
        assertEquals("Destination should retain original value", 10L, dst.get());
    }

    /*** 6. Passing a null Converter – allowed because the method never uses it ***/
    @Test
    public void toAtomicLong_nullConverter_isAccepted() {
        AtomicLong src = new AtomicLong(5L);
        AtomicLong dst = AtomicLongConversions.toAtomicLong(src, null);
        assertEquals(5L, dst.get());
    }

    /*** 7. Passing a real Converter instance – still ignored ***/
    @Test
    public void toAtomicLong_realConverter_isIgnored() {
        Converter converter = new Converter(new ConverterOptions());
        AtomicLong src = new AtomicLong(77L);
        AtomicLong dst = AtomicLongConversions.toAtomicLong(src, converter);
        assertEquals(77L, dst.get());
    }
}
