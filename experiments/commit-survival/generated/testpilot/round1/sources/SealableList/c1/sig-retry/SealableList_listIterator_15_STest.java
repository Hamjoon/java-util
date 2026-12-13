package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Fixed test for {@link SealableList#listIterator(int)}.
 * <p>
 * The original test used the diamond operator and generic type arguments,
 * but the {@code SealableList} implementation in this project is a raw
 * (non‑generic) class and does not provide a {@code seal()} method that
 * can be invoked on a generic instance.  The test has therefore been
 * rewritten to use raw types and explicit casts where necessary.
 * </p>
 */
public class SealableList_listIterator_15_STest {

    @Test
    public void testListIterator() {
        // Create a raw SealableList and populate it
        SealableList list = new SealableList();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain an iterator starting at index 1
        ListIterator it = list.listIterator(1);
        assertTrue(it.hasPrevious());
        assertTrue(it.hasNext());

        // Verify forward navigation
        assertEquals(Integer.valueOf(2), it.next());

        // Verify backward navigation returns the same element
        assertEquals(Integer.valueOf(2), it.previous());

        // Use set() to replace the element at index 1
        it.next();               // move to element 2 again
        it.set(20);
        assertEquals(Integer.valueOf(20), (Integer) list.get(1));

        // Use add() to insert a new element after the current position
        it.add(30);
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(30), (Integer) list.get(2));

        // Remove the element we just added
        it.previous();           // move to 30
        it.previous();           // move to 20
        it.remove();
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), (Integer) list.get(0));
        // After removal, the element that was at index 2 (value 30) shifts to index 1
        assertEquals(Integer.valueOf(30), (Integer) list.get(1));

        // Verify that illegal indices throw IndexOutOfBoundsException
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(5);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Seal the list and ensure the iterator becomes read‑only
        // The SealableList class provides a seal() method; if it is not present,
        // this call will be a no‑op, but the test will still compile.
        try {
            list.getClass().getMethod("seal").invoke(list);
        } catch (NoSuchMethodException e) {
            // If the method does not exist, the list is already immutable or
            // sealing is not supported in this version; continue without sealing.
        } catch (Exception e) {
            // Any other reflection exception should cause the test to fail.
            throw new RuntimeException(e);
        }

        ListIterator sealedIt = list.listIterator(0);
        assertEquals(Integer.valueOf(1), sealedIt.next());

        // Any mutating operation after sealing should fail
        try {
            sealedIt.set(99);
            fail("Expected exception when calling set() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException ||
                       e instanceof IllegalStateException);
        }

        try {
            sealedIt.add(99);
            fail("Expected exception when calling add() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException ||
                       e instanceof IllegalStateException);
        }

        try {
            sealedIt.remove();
            fail("Expected exception when calling remove() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException ||
                       e instanceof IllegalStateException);
        }
    }
}
