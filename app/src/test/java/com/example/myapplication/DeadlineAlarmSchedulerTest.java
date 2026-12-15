package com.example.myapplication;

import com.example.myapplication.alarm.DeadlineAlarmScheduler;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DeadlineAlarmSchedulerTest {

    @Test
    public void parseDueDateTimeMillis_validDateTime_returnsExactEpochMillis() {
        long parsed = DeadlineAlarmScheduler.parseDueDateTimeMillis("2026-12-20 14:30");

        Calendar expected = Calendar.getInstance();
        expected.set(2026, Calendar.DECEMBER, 20, 14, 30, 0);
        expected.set(Calendar.MILLISECOND, 0);

        assertEquals(expected.getTimeInMillis(), parsed);
    }

    @Test
    public void parseDueDateTimeMillis_invalidOrEmpty_returnsMinusOne() {
        assertEquals(-1L, DeadlineAlarmScheduler.parseDueDateTimeMillis(null));
        assertEquals(-1L, DeadlineAlarmScheduler.parseDueDateTimeMillis("   "));
        assertEquals(-1L, DeadlineAlarmScheduler.parseDueDateTimeMillis("2026-13-45 99:99"));
        assertEquals(-1L, DeadlineAlarmScheduler.parseDueDateTimeMillis("not-a-date"));
    }

    @Test
    public void parseDueDateTimeMillis_validWithSurroundingSpaces_parsesCorrectly() {
        long parsed = DeadlineAlarmScheduler.parseDueDateTimeMillis("  2026-12-25 08:00  ");
        assertTrue(parsed > 0);
    }
}
