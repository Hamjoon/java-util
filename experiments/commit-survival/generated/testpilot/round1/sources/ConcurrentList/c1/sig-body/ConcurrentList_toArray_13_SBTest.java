// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // 1️⃣ Zero‑length array – a new array should be allocated
        Integer[] zeroLen = list.toArray(new Integer[0]);
        assertEquals(3, zeroLen.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, zeroLen);

        // 2️⃣ Exact‑size array – the same array instance should be returned
        Integer[] exact = new Integer[3];
        Integer[] exactResult = list.toArray(exact);
        assertSame(exact, exactResult);
        assertArrayEquals(new Integer[]{10, 20, 30}, exactResult);

        // 3️⃣ Larger array – the supplied array is returned and the element after the last
        //    list entry is set to null (per List.toArray contract)
        Integer[] larger = new Integer[5];
        Integer[] largerResult = list.toArray(larger);
        assertSame(larger, largerResult);
        assertEquals(5, largerResult.length);
        assertArrayEquals(new Integer[]{10, 20, 30, null, null}, largerResult);

        // 4️⃣ Snapshot semantics – modifications after toArray must not affect the previously
        //    obtained array
        list.add(40);
        assertEquals(3, zeroLen.length);
        assertArrayEquals(new Integer[]{10, 20, 30}, zeroLen);
    }
}
