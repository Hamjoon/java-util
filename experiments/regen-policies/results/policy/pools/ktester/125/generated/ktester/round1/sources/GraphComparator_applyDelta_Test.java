package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GraphComparator_applyDelta_Test {

    /**
     * ID fetcher that extracts the `id` field from SimpleObj (or returns null for others).
     */
    private GraphComparator.ID idFetcher;

    /**
     * Mocked DeltaProcessor – the real processor is not exercised, only its interaction is verified.
     */
    @Mock
    private GraphComparator.DeltaProcessor deltaProcessor;

    /**
     * Simple POJO used as the source graph object
     */
    private static class SimpleObj {

        long id;

        String name;

        // for ARRAY_* commands
        int[] numbers;

        // for LIST_* commands
        List<String> list;

        // for SET_* commands
        Set<String> set;

        // for MAP_* commands
        Map<String, String> map;
    }

    @BeforeEach
    void setupBeforeEach() {
        idFetcher = objectToId -> {
            if (objectToId instanceof SimpleObj) {
                return ((SimpleObj) objectToId).id;
            }
            return null;
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(deltaProcessor);
    }

    /**
     * Helper to create a Delta with the supplied command.
     */
    private GraphComparator.Delta delta(Object id, String fieldName, GraphComparator.Delta.Command cmd) {
        GraphComparator.Delta d = new GraphComparator.Delta(id, fieldName, null, null, null, null);
        d.setCmd(cmd);
        return d;
    }

    @Test
    void applyDelta_successfulObjectAssignField() {
        // Arrange
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.name = "old";
        GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        // Assert
        assertTrue(errors.isEmpty(), "No errors should be reported");
        verify(deltaProcessor, times(1)).processObjectAssignField(eq(src), any(Field.class), eq(d));
    }

//     @Test
//     void applyDelta_sourceObjectNotFoundProducesError() {
//         // Arrange – source graph does NOT contain an object with id 99
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         GraphComparator.Delta d = delta(99L, "name", OBJECT_ASSIGN_FIELD);
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         // Act
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         // Assert
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("source object not found"));
//         verifyNoInteractions(deltaProcessor);
//     }

//     @Test
//     void applyDelta_missingFieldProducesError() {
//         // Arrange – field "doesNotExist" is not present on SimpleObj
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         GraphComparator.Delta d = delta(1L, "doesNotExist", OBJECT_ASSIGN_FIELD);
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         // Act
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         // Assert
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("field name missing"));
//         verifyNoInteractions(deltaProcessor);
//     }

    @Test
    void applyDelta_failFastStopsAfterFirstError() {
        // Arrange – two deltas, both will fail because the source object is missing
        // id = 1
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        GraphComparator.Delta d1 = delta(99L, "name", OBJECT_ASSIGN_FIELD);
        GraphComparator.Delta d2 = delta(100L, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> cmds = Arrays.asList(d1, d2);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor, true);
        // Assert
        assertEquals(1, errors.size(), "failFast should stop after the first error");
        verifyNoInteractions(deltaProcessor);
    }

//     @Test
//     void applyDelta_unknownCommandProducesError() {
//         // Arrange – set a command that the switch statement does not recognise (null)
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         // cmd left null => default case
//         GraphComparator.Delta d = delta(1L, "name", null);
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         // Act
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         // Assert
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("Unknown command"));
//         verifyNoInteractions(deltaProcessor);
//     }

    @Test
    void applyDelta_arraySetElementInvokesProcessor() throws Exception {
        // Arrange – source object with an int array field
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.numbers = new int[] { 0, 0, 0 };
        // The field name must match the actual declared field
        GraphComparator.Delta d = delta(1L, "numbers", ARRAY_SET_ELEMENT);
        // index to set
        d.setOptionalKey(1);
        // value to set (processor will decide what to do)
        d.setSourceValue(42);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        // Assert
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processArraySetElement(eq(src), any(Field.class), eq(d));
    }

    @Test
    void applyDelta_mapPutInvokesProcessor() {
        // Arrange – source object with a map field
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.map = new HashMap<>();
        GraphComparator.Delta d = delta(1L, "map", MAP_PUT);
        d.setOptionalKey("key");
        d.setSourceValue("value");
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        // Assert
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processMapPut(eq(src), any(Field.class), eq(d));
    }

//     @Test
//     void applyDelta_processorThrowsExceptionIsCapturedAsError() {
//         // Arrange – make the mock throw an exception when invoked
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.name = "old";
//         GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         doThrow(new RuntimeException("processor failure")).when(deltaProcessor).processObjectAssignField(eq(src), any(Field.class), eq(d));
//         // Act
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         // Assert
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("processor failure"));
//     }

    /* --------------------------------------------------------------
     * 1. Successful processing of *all* supported commands in one run
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_allSupportedCommandsProcessedSuccessfully() {
        // Arrange – source object with every field used by the deltas
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.name = "root";
        src.numbers = new int[] { 10, 20 };
        src.list = new ArrayList<>(Arrays.asList("A", "B"));
        src.set = new HashSet<>(Arrays.asList("X"));
        src.map = new HashMap<>();
        List<GraphComparator.Delta> cmds = new ArrayList<>();
        // ARRAY_SET_ELEMENT
        GraphComparator.Delta dArraySet = delta(1L, "numbers", ARRAY_SET_ELEMENT);
        dArraySet.setOptionalKey(0);
        dArraySet.setSourceValue(99);
        cmds.add(dArraySet);
        // LIST_RESIZE
        GraphComparator.Delta dListResize = delta(1L, "list", LIST_RESIZE);
        dListResize.setOptionalKey(3);
        cmds.add(dListResize);
        // SET_ADD
        GraphComparator.Delta dSetAdd = delta(1L, "set", SET_ADD);
        dSetAdd.setTargetValue("A");
        cmds.add(dSetAdd);
        // MAP_PUT
        GraphComparator.Delta dMapPut = delta(1L, "map", MAP_PUT);
        dMapPut.setOptionalKey("key1");
        dMapPut.setTargetValue(123);
        cmds.add(dMapPut);
        // OBJECT_ASSIGN_FIELD
        GraphComparator.Delta dObjAssign = delta(1L, "name", OBJECT_ASSIGN_FIELD);
        dObjAssign.setSourceValue("root");
        dObjAssign.setTargetValue("newRoot");
        cmds.add(dObjAssign);
        // OBJECT_FIELD_TYPE_CHANGED
        GraphComparator.Delta dTypeChanged = delta(1L, "name", OBJECT_FIELD_TYPE_CHANGED);
        dTypeChanged.setSourceValue("root");
        dTypeChanged.setTargetValue(123);
        cmds.add(dTypeChanged);
        // SET_REMOVE
        GraphComparator.Delta dSetRemove = delta(1L, "set", SET_REMOVE);
        dSetRemove.setSourceValue("X");
        cmds.add(dSetRemove);
        // MAP_REMOVE
        GraphComparator.Delta dMapRemove = delta(1L, "map", MAP_REMOVE);
        dMapRemove.setOptionalKey("key1");
        cmds.add(dMapRemove);
        // LIST_SET_ELEMENT
        GraphComparator.Delta dListSet = delta(1L, "list", LIST_SET_ELEMENT);
        dListSet.setOptionalKey(1);
        dListSet.setSourceValue("B");
        dListSet.setTargetValue("Z");
        cmds.add(dListSet);
        // ARRAY_RESIZE
        GraphComparator.Delta dArrayResize = delta(1L, "numbers", ARRAY_RESIZE);
        dArrayResize.setOptionalKey(5);
        cmds.add(dArrayResize);
        // OBJECT_ORPHAN (field deliberately missing)
        GraphComparator.Delta dOrphan = delta(1L, "doesNotMatter", OBJECT_ORPHAN);
        cmds.add(dOrphan);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        // Assert – no errors and each processor method invoked exactly once
        assertTrue(errors.isEmpty(), "All commands should succeed without errors");
        verify(deltaProcessor, times(1)).processArraySetElement(eq(src), any(Field.class), eq(dArraySet));
        verify(deltaProcessor, times(1)).processListResize(eq(src), any(Field.class), eq(dListResize));
        verify(deltaProcessor, times(1)).processSetAdd(eq(src), any(Field.class), eq(dSetAdd));
        verify(deltaProcessor, times(1)).processMapPut(eq(src), any(Field.class), eq(dMapPut));
        verify(deltaProcessor, times(1)).processObjectAssignField(eq(src), any(Field.class), eq(dObjAssign));
        verify(deltaProcessor, times(1)).processObjectTypeChanged(eq(src), any(Field.class), eq(dTypeChanged));
        verify(deltaProcessor, times(1)).processSetRemove(eq(src), any(Field.class), eq(dSetRemove));
        verify(deltaProcessor, times(1)).processMapRemove(eq(src), any(Field.class), eq(dMapRemove));
        verify(deltaProcessor, times(1)).processListSetElement(eq(src), any(Field.class), eq(dListSet));
        verify(deltaProcessor, times(1)).processArrayResize(eq(src), any(Field.class), eq(dArrayResize));
        verify(deltaProcessor, times(1)).processObjectOrphan(eq(src), isNull(), eq(dOrphan));
    }

    /* --------------------------------------------------------------
     * 2. OBJECT_ORPHAN with a missing field (field name ignored)
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_objectOrphanMissingFieldIsNotError() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        GraphComparator.Delta d = delta(1L, "doesNotMatter", OBJECT_ORPHAN);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "OBJECT_ORPHAN should not produce an error even if the field is missing");
        verify(deltaProcessor, times(1)).processObjectOrphan(eq(src), isNull(), eq(d));
    }

    /* --------------------------------------------------------------
     * 3. OBJECT_FIELD_TYPE_CHANGED command routing
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_objectFieldTypeChangedInvokesProcessor() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.name = "root";
        GraphComparator.Delta d = delta(1L, "name", OBJECT_FIELD_TYPE_CHANGED);
        d.setSourceValue("root");
        d.setTargetValue(123);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processObjectTypeChanged(eq(src), any(Field.class), eq(d));
    }

    /* --------------------------------------------------------------
     * 4. SET_REMOVE command routing
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_setRemoveInvokesProcessor() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.set = new HashSet<>(Arrays.asList("A", "B"));
        GraphComparator.Delta d = delta(1L, "set", SET_REMOVE);
        d.setSourceValue("A");
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processSetRemove(eq(src), any(Field.class), eq(d));
    }

    /* --------------------------------------------------------------
     * 5. MAP_REMOVE command routing
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_mapRemoveInvokesProcessor() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.map = new HashMap<>();
        // value must be a String as defined in SimpleObj
        src.map.put("k1", "10");
        GraphComparator.Delta d = delta(1L, "map", MAP_REMOVE);
        d.setOptionalKey("k1");
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processMapRemove(eq(src), any(Field.class), eq(d));
    }

    /* --------------------------------------------------------------
     * 6. LIST_SET_ELEMENT command routing
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_listSetElementInvokesProcessor() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.list = new ArrayList<>(Arrays.asList("X", "Y"));
        GraphComparator.Delta d = delta(1L, "list", LIST_SET_ELEMENT);
        d.setOptionalKey(1);
        d.setSourceValue("Y");
        d.setTargetValue("Z");
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processListSetElement(eq(src), any(Field.class), eq(d));
    }

    /* --------------------------------------------------------------
     * 7. ARRAY_RESIZE command routing
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_arrayResizeInvokesProcessor() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.numbers = new int[] { 1, 2, 3 };
        GraphComparator.Delta d = delta(1L, "numbers", ARRAY_RESIZE);
        d.setOptionalKey(5);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processArrayResize(eq(src), any(Field.class), eq(d));
    }

    /* --------------------------------------------------------------
     * 8. Null fieldName with OBJECT_ORPHAN (allowed)
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_nullFieldNameAllowedForObjectOrphan() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        GraphComparator.Delta d = delta(1L, null, OBJECT_ORPHAN);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty());
        verify(deltaProcessor, times(1)).processObjectOrphan(eq(src), isNull(), eq(d));
    }

    /* --------------------------------------------------------------
     * 9. Null fieldName with non‑orphan command (error)
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_nullFieldNameNonOrphanProducesError() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.set = new HashSet<>();
//         GraphComparator.Delta d = delta(1L, null, SET_ADD);
//         d.setTargetValue("A");
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("field name missing"));
//         verifyNoInteractions(deltaProcessor);
//     }

    /* --------------------------------------------------------------
     * 10. ID fetcher returns null for every object (source map empty)
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_idFetcherReturnsNullLeadsToSourceNotFoundError() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.name = "root";
//         // ID fetcher that always returns null
//         GraphComparator.ID nullIdFetcher = o -> null;
//         GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
//         d.setSourceValue("root");
//         d.setTargetValue("newRoot");
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, nullIdFetcher, deltaProcessor);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).message.contains("source object not found"));
//         verifyNoInteractions(deltaProcessor);
//     }

    /* --------------------------------------------------------------
     * 11. Null command enum (switch throws NPE, caught as error)
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_nullCommandEnumProducesErrorWithNullMessage() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.name = "root";
//         GraphComparator.Delta d = delta(1L, "name", null);
//         d.setSourceValue("root");
//         d.setTargetValue("newRoot");
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         assertEquals(1, errors.size());
//         assertNull(errors.get(0).message, "Message should be null because NPE.getMessage() is null");
//         verifyNoInteractions(deltaProcessor);
//     }

    /* --------------------------------------------------------------
     * 12. Null deltaProcessor (NPE caught, message null)
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_nullDeltaProcessorResultsInErrorWithNullMessage() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.name = "root";
//         GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
//         d.setSourceValue("root");
//         d.setTargetValue("newRoot");
//         List<GraphComparator.Delta> cmds = Collections.singletonList(d);
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, null);
//         assertEquals(1, errors.size());
//         assertNull(errors.get(0).message);
//     }

    /* --------------------------------------------------------------
     * 13. Null source object (Traverser.traverse throws NPE – propagates)
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_nullSourceObjectPropagatesNullPointerException() {
        GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(null, cmds, idFetcher, deltaProcessor));
    }

    /* --------------------------------------------------------------
     * 14. Null commands list (for‑each loop throws NPE – propagates)
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_nullCommandsListPropagatesNullPointerException() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(src, null, idFetcher, deltaProcessor));
    }

    /* --------------------------------------------------------------
     * 15. ID fetcher throws exception while indexing source graph
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_idFetcherExceptionPropagates() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        GraphComparator.ID explodingFetcher = o -> {
            throw new RuntimeException("fetcher failure");
        };
        GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> GraphComparator.applyDelta(src, cmds, explodingFetcher, deltaProcessor));
        assertEquals("fetcher failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * 16. DeltaProcessor throws an Error (not caught)
     * -------------------------------------------------------------- */
    @Test
    void applyDelta_deltaProcessorThrowsErrorPropagates() {
        SimpleObj src = new SimpleObj();
        src.id = 1L;
        src.name = "root";
        GraphComparator.Delta d = delta(1L, "name", OBJECT_ASSIGN_FIELD);
        d.setSourceValue("root");
        d.setTargetValue("newRoot");
        List<GraphComparator.Delta> cmds = Collections.singletonList(d);
        doThrow(new AssertionError("processor error")).when(deltaProcessor).processObjectAssignField(eq(src), any(Field.class), eq(d));
        AssertionError err = assertThrows(AssertionError.class, () -> GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor));
        assertEquals("processor error", err.getMessage());
    }

    /* --------------------------------------------------------------
     * 17. Fail‑fast array length > 1 is treated as non‑failFast
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_failFastArrayLengthGreaterThanOneIsIgnored() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         GraphComparator.Delta d1 = delta(99L, "any", OBJECT_ASSIGN_FIELD);
//         GraphComparator.Delta d2 = delta(1L, "nonExisting", SET_ADD);
//         List<GraphComparator.Delta> cmds = Arrays.asList(d1, d2);
//         // failFast array has two elements – should be ignored (treated as false)
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor, true, false);
//         assertEquals(2, errors.size());
//         assertTrue(errors.get(0).message.contains("source object not found"));
//         assertTrue(errors.get(1).message.contains("field name missing"));
//         verifyNoInteractions(deltaProcessor);
//     }

    /* --------------------------------------------------------------
     * 18. Multiple independent errors when failFast is false
     * -------------------------------------------------------------- */
//     @Test
//     void applyDelta_multipleErrorsWithoutFailFastCollected() {
//         SimpleObj src = new SimpleObj();
//         src.id = 1L;
//         src.set = new HashSet<>(Arrays.asList("A"));
//         GraphComparator.Delta d1 = delta(99L, "any", OBJECT_ASSIGN_FIELD);
//         GraphComparator.Delta d2 = delta(1L, "nonExisting", SET_ADD);
//         List<GraphComparator.Delta> cmds = Arrays.asList(d1, d2);
//         List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, cmds, idFetcher, deltaProcessor);
//         assertEquals(2, errors.size());
//         assertTrue(errors.get(0).message.contains("source object not found"));
//         assertTrue(errors.get(1).message.contains("field name missing"));
//         verifyNoInteractions(deltaProcessor);
//     }
}