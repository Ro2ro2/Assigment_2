package com.masroofy;

import com.masroofy.controller.CycleManager;
import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.DailyLimit;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

/**
 * Unit tests for CycleManager.
 *
 * Uses simple anonymous-class stubs instead of a mocking framework
 * so no extra dependency is needed.  All stubs implement only what
 * this test file exercises.
 */
public class CycleManagerTest {

    // ---- Minimal stub DAO implementations ----------------------------- //

    /** Returns null by default (no active cycle). */
    private static CycleDAO noActiveCycleDAO() {
        return new CycleDAO() {
            @Override public AllowanceCycle getActiveCycle() { return null; }
            @Override public int insertCycle(AllowanceCycle c) { return 1; }
            @Override public void deactivateCycle(int id) {}
            @Override public void updateRemainingBalance(int id, double b) {}
        };
    }

    /** Returns a fake active cycle. */
    private static CycleDAO withActiveCycleDAO() {
        return new CycleDAO() {
            @Override public AllowanceCycle getActiveCycle() {
                return new AllowanceCycle(
                        1, 1000, LocalDate.now(), LocalDate.now().plusDays(30), 1000, true
                );
            }
            @Override public int insertCycle(AllowanceCycle c) { return 1; }
            @Override public void deactivateCycle(int id) {}
            @Override public void updateRemainingBalance(int id, double b) {}
        };
    }

    private static DailyLimitDAO stubDailyLimitDAO() {
        return new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int cycleId) { return null; }
            @Override public void updateDailyLimit(int cycleId, double v) {}
        };
    }

    // ------------------------------------------------------------------ //
    //  Tests
    // ------------------------------------------------------------------ //

    @Test
    public void createCycle_validInput_returnsPositiveId() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        LocalDate start = LocalDate.now();
        LocalDate end   = start.plusDays(30);

        int id = manager.createCycle(1000, start, end);
        assertTrue(id > 0, "Expected a positive cycle id");
    }

    @Test
    public void createCycle_negativeAmount_returnsMinusOne() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        int id = manager.createCycle(-500, LocalDate.now(), LocalDate.now().plusDays(10));
        assertEquals(-1, id);
    }

    @org.testng.annotations.Test
    public void createCycle_zeroAmount_returnsMinusOne() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        int id = manager.createCycle(0, LocalDate.now(), LocalDate.now().plusDays(10));
        assertEquals(-1, id);
    }

    @Test
    public void createCycle_endBeforeStart_returnsMinusOne() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        LocalDate start = LocalDate.now();
        LocalDate end   = start.minusDays(5);         // end BEFORE start → invalid

        int id = manager.createCycle(1000, start, end);
        assertEquals(-1, id);
    }

    @Test
    public void createCycle_endEqualsStart_returnsMinusOne() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        LocalDate today = LocalDate.now();
        int id = manager.createCycle(500, today, today);  // same day → not strictly after
        assertEquals(-1, id);
    }

    @Test
    public void hasActiveCycle_whenNoneExists_returnsFalse() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        assertFalse(manager.hasActiveCycle());
    }

    @Test
    public void hasActiveCycle_whenOneExists_returnsTrue() {
        CycleManager manager = new CycleManager(withActiveCycleDAO(), stubDailyLimitDAO());
        assertTrue(manager.hasActiveCycle());
    }

    @Test
    public void resetCycle_whenActive_returnsTrue() {
        CycleManager manager = new CycleManager(withActiveCycleDAO(), stubDailyLimitDAO());
        assertTrue(manager.resetCycle());
    }

    @Test
    public void resetCycle_whenNoneActive_returnsFalse() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        assertFalse(manager.resetCycle());
    }

    @Test
    public void getRemainingDays_normalCase_correctCount() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        LocalDate today = LocalDate.now();
        LocalDate end   = today.plusDays(10);
        assertEquals(10, manager.getRemainingDays(end, today));
    }

    @Test
    public void getRemainingDays_lastDay_returnsAtLeastOne() {
        CycleManager manager = new CycleManager(noActiveCycleDAO(), stubDailyLimitDAO());
        LocalDate today = LocalDate.now();
        // end == today → 0 raw days → should return 1 (safety guard)
        assertEquals(1, manager.getRemainingDays(today, today));
    }
}