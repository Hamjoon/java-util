package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.ArgumentMatchers;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBUTest {

    /** Simple POJO used as source graph object */
    static class MyClass {
        private final int id;
        private String value;

        MyClass(int id, String value) {
            this.id = id;
            this.value = value;
        }

        public int getId() {
            return id;
        }
    }

    /**
     * Helper to build a {@link Delta} instance via reflection – avoids dependence on a particular
     * constructor signature. The current {@code Delta} class does not expose a no‑arg constructor,
     * it requires six arguments. We invoke that constructor with the values we care about and
     * {@code null} for the remaining ones, then we set the fields directly to be certain the
     * instance matches what the test expects.
     */
    private Delta makeDelta(Command cmd, Object id, String fieldName, Object value) throws Exception {
        // The constructor signature (based on the compilation error) is:
        // Delta(Object cmd, Object id, String fieldName, Object value, Object oldValue, Object extra)
        Constructor<Delta> ctor = Delta.class.getDeclaredConstructor(Object.class, Object.class,
                String.class, Object.class, Object.class, Object.class);
        ctor.setAccessible(true);
        Delta d = ctor.newInstance(cmd, id, fieldName, value, null, null);

        // Ensure the fields are set exactly as the test expects (defensive, in case the ctor
        // does something else internally).
        Field fCmd = Delta.class.getDeclaredField("cmd");
        Field fId = Delta.class.getDeclaredField("id");
        Field fField = Delta.class.getDeclaredField("fieldName");
        Field fValue = Delta.class.getDeclaredField("value");

        fCmd.setAccessible(true);
        fId.setAccessible(true);
        fField.setAccessible(true);
        fValue.setAccessible(true);

        fCmd.set(d, cmd);
        fId.set(d, id);
        fField.set(d, fieldName);
        fValue.set(d, value);
        return d;
    }

    @Test
    public void testApplyDelta() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – source graph with a single object (id = 1)
        // -----------------------------------------------------------------
        MyClass source = new MyClass(1, "original");
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Not a MyClass");
        };

        // -----------------------------------------------------------------
        // Arrange – mock DeltaProcessor
        // -----------------------------------------------------------------
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // For OBJECT_ORPHAN we want the processor to throw an exception so we can verify error handling.
        doThrow(new RuntimeException("processor failure"))
                .when(processor).processObjectOrphan(eq(source), ArgumentMatchers.isNull(), ArgumentMatchers.any(Delta.class));

        // -----------------------------------------------------------------
        // Arrange – build a list of deltas covering several branches
        // -----------------------------------------------------------------
        List<Delta> deltas = new ArrayList<>();

        // 1) Valid OBJECT_ASSIGN_FIELD – should be processed without error.
        Delta deltaSuccess = makeDelta(Command.OBJECT_ASSIGN_FIELD, 1, "value", "newValue");
        deltas.add(deltaSuccess);

        // 2) Source object not found (id = 2) – should generate a DeltaError.
        Delta deltaMissingSource = makeDelta(Command.OBJECT_ASSIGN_FIELD, 2, "value", "ignored");
        deltas.add(deltaMissingSource);

        // 3) Field name missing on the source object – should generate a DeltaError.
        Delta deltaMissingField = makeDelta(Command.OBJECT_ASSIGN_FIELD, 1, "nonExistentField", "ignored");
        deltas.add(deltaMissingField);

        // 4) OBJECT_ORPHAN that triggers an exception inside the processor – should generate a DeltaError.
        Delta deltaProcessorException = makeDelta(Command.OBJECT_ORPHAN, 1, null, null);
        deltas.add(deltaProcessorException);

        // -----------------------------------------------------------------
        // Act – apply the deltas
        // -----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor, false);

        // -----------------------------------------------------------------
        // Assert – verify the expected outcomes
        // -----------------------------------------------------------------
        // 1) Exactly three errors (missing source, missing field, processor exception)
        assertThat(errors, hasSize(3));

        // Verify each error message contains the expected hint
        assertThat(errors.get(0).getError(),
                containsString("source object not found"));
        assertThat(errors.get(1).getError(),
                containsString("field name missing"));
        assertThat(errors.get(2).getError(),
                containsString("processor failure"));

        // Verify that the successful delta caused a call to processObjectAssignField
        verify(processor, times(1))
                .processObjectAssignField(eq(source), ArgumentMatchers.any(Field.class), eq(deltaSuccess));

        // Verify that processObjectAssignField was NOT called for the deltas that failed earlier
        verify(processor, never())
                .processObjectAssignField(eq(source), ArgumentMatchers.any(Field.class), eq(deltaMissingSource));
        verify(processor, never())
                .processObjectAssignField(eq(source), ArgumentMatchers.any(Field.class), eq(deltaMissingField));

        // Verify that processObjectOrphan was called once and threw the exception
        verify(processor, times(1))
                .processObjectOrphan(eq(source), ArgumentMatchers.isNull(), eq(deltaProcessorException));
    }
}
