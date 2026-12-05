package com.example.myapplication;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapplication.data.local.ClassDao;
import com.example.myapplication.data.local.SchedulerContract;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.model.CourseClass;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented test untuk memverifikasi operasi CRUD SQLite pada {@link ClassDao}.
 */
@RunWith(AndroidJUnit4.class)
public class ClassDaoTest {

    private Context context;
    private SchedulerDbHelper dbHelper;
    private ClassDao classDao;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
        dbHelper = new SchedulerDbHelper(context);
        classDao = new ClassDao(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
    }

    @Test
    public void crudOperations_workCorrectly() {
        // 1. Insert
        CourseClass created = new CourseClass(
                "Pemrograman Bergerak",
                "Senin, Rabu",
                "08:00",
                "09:40",
                "Lab 301",
                "A",
                "Dr. Budi"
        );
        classDao.addClass(created);
        assertTrue(created.getId() > 0);

        // 2. Read by ID & Read All
        CourseClass fetched = classDao.getClassById(created.getId());
        assertNotNull(fetched);
        assertEquals(created.getId(), fetched.getId());
        assertEquals("Pemrograman Bergerak", fetched.getName());
        assertEquals("Senin, Rabu", fetched.getDays());
        assertEquals("08:00", fetched.getStartTime());
        assertEquals("09:40", fetched.getEndTime());
        assertEquals("Lab 301", fetched.getRoom());
        assertEquals("A", fetched.getSection());
        assertEquals("Dr. Budi", fetched.getProfessor());

        List<CourseClass> allClasses = classDao.getAllClasses();
        assertEquals(1, allClasses.size());
        assertEquals(created.getId(), allClasses.get(0).getId());
        assertEquals("Pemrograman Bergerak", allClasses.get(0).getName());

        // 3. Update
        fetched.setName("Pemrograman Mobile Lanjut");
        fetched.setRoom("Ruang 402");
        fetched.setEndTime("10:00");
        assertTrue(classDao.updateClass(fetched));

        CourseClass updated = classDao.getClassById(created.getId());
        assertNotNull(updated);
        assertEquals("Pemrograman Mobile Lanjut", updated.getName());
        assertEquals("Ruang 402", updated.getRoom());
        assertEquals("10:00", updated.getEndTime());

        // Update non-existent ID returns false
        CourseClass missing = new CourseClass(99999L, "X", "Selasa", "10:00", "11:00", "R1", "B", "Prof");
        assertFalse(classDao.updateClass(missing));

        // 4. Delete
        assertTrue(classDao.deleteClass(created.getId()));
        assertNull(classDao.getClassById(created.getId()));
        assertTrue(classDao.getAllClasses().isEmpty());

        // Delete non-existent ID returns false
        assertFalse(classDao.deleteClass(created.getId()));
    }
}
