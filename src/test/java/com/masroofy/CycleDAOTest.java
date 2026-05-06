// src/test/java/com/masroofy/CycleDAOTest.java
package com.masroofy;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.masroofy.data.CycleDAO;
import com.masroofy.model.AllowanceCycle;

class CycleDAOTest {

    // Override DB_URL to ":memory:" for tests — override in setUp
    @Test
    void insertAndRetrieveCycle() {
        AllowanceCycle cycle = new AllowanceCycle(
            3000,
            LocalDate.of(2026, 5, 1),
            LocalDate.of(2026, 5, 31),
            3000
        );
        CycleDAO dao = new CycleDAO();
        int id = dao.insertCycle(cycle);
        assertTrue(id > 0);

        AllowanceCycle retrieved = dao.getActiveCycle();
        assertNotNull(retrieved);
        assertEquals(3000, retrieved.getAmount());
    }
}