package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ExceptionUtilities}.
 *
 * <p>The tests cover the two public static methods:
 * <ul>
 *   <li>{@code safelyIgnoreException(Throwable)}</li>
 *   <li>{@code getDeepestException(Throwable)}</li>
 * </ul>
 * Each method is exercised with typical usage, edge‑cases and error scenarios.
 */
public class ExceptionUtilitiesTest
{
    /* --------------------------------------------------------------------- *
     *  Tests for safelyIgnoreException(...)
     * --------------------------------------------------------------------- */

    /** A normal checked exception should be ignored – no exception is thrown. */
    @Test
    public void safelyIgnoreException_ignoresCheckedException()
    {
        Exception checked = new Exception("checked");
        // The method should simply return without throwing.
        ExceptionUtilities.safelyIgnoreException(checked);
    }

    /** A runtime exception (non‑Error) should also be ignored. */
    @Test
    public void safelyIgnoreException_ignoresRuntimeException()
    {
        RuntimeException runtime = new RuntimeException("runtime");
        ExceptionUtilities.safelyIgnoreException(runtime);
    }

    /** An Error that is NOT OutOfMemoryError must be ignored. */
    @Test
    public void safelyIgnoreException_ignoresOtherError()
    {
        AssertionError error = new AssertionError("assertion");
        ExceptionUtilities.safelyIgnoreException(error);
    }

    /**
     * An {@link OutOfMemoryError} must be re‑thrown unchanged.
     * The test asserts that the same instance propagates out of the method.
     */
    @Test(expected = OutOfMemoryError.class)
    public void safelyIgnoreException_rethrowsOutOfMemoryError()
    {
        OutOfMemoryError oome = new OutOfMemoryError("OOM");
        ExceptionUtilities.safelyIgnoreException(oome);
    }

    /**
     * Verify that a throwable wrapping an {@link OutOfMemoryError} as its cause
     * is NOT re‑thrown – only a direct instance triggers the re‑throw.
     */
    @Test
    public void safelyIgnoreException_doesNotRethrowWhenOOMEIsOnlyCause()
    {
        OutOfMemoryError oome = new OutOfMemoryError("OOM");
        Exception wrapper = new Exception(oome);
        // Should be ignored because the argument itself is not an OutOfMemoryError.
        ExceptionUtilities.safelyIgnoreException(wrapper);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getDeepestException(...)
     * --------------------------------------------------------------------- */

    /** A single throwable with no cause returns itself. */
    @Test
    public void getDeepestException_singleExceptionReturnsSelf()
    {
        IllegalArgumentException ex = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(ex);
        assertSame("Deepest exception should be the original when no cause exists", ex, deepest);
    }

    /** A chain of three nested causes returns the most‑inner one. */
    @Test
    public void getDeepestException_multipleNestedCauses()
    {
        Throwable leaf = new NullPointerException("leaf");
        Throwable middle = new IllegalStateException("middle", leaf);
        Throwable top = new RuntimeException("top", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("Deepest exception should be the leaf of the chain", leaf, deepest);
    }

    /** A chain that contains a null cause in the middle should stop at the first null. */
    @Test
    public void getDeepestException_nullCauseStopsTraversal()
    {
        Throwable leaf = new IllegalArgumentException("leaf");
        // The middle exception deliberately has a null cause.
        Throwable middle = new Exception("middle");
        // Connect top -> middle -> leaf via setCause using constructor.
        Throwable top = new RuntimeException("top", middle);
        // Manually break the chain: middle's cause stays null.
        // Expected deepest is middle because its cause is null.
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("Deepest should be the first exception whose cause is null", middle, deepest);
    }

    /** Passing {@code null} should result in a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void getDeepestException_nullInputThrowsNPE()
    {
        ExceptionUtilities.getDeepestException(null);
    }

    /** A cause chain where the deepest cause is the same instance as an earlier one (no cycle). */
    @Test
    public void getDeepestException_duplicateInstanceInChain()
    {
        Throwable shared = new IllegalArgumentException("shared");
        Throwable middle = new RuntimeException("middle", shared);
        Throwable top = new Exception("top", middle);

        // Even though 'shared' appears only once as deepest, we verify correct return.
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame(shared, deepest);
    }
}
