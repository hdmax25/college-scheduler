package com.example.myapplication;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapplication.data.local.ExamDao;
import com.example.myapplication.data.local.SchedulerContract;
import com.example.myapplication.data.local.SchedulerDbHelper;
import com.example.myapplication.model.Exam;
import com.example.myapplication.util.ItemSorter;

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
 * Instrumented test untuk memverifikasi operasi CRUD SQLite, penanganan {@code location}
 * (terisi dan null/kosong), serta persistensi status selesai pada {@link ExamDao}.
 */
@RunWith(AndroidJUnit4.class)
public class ExamDaoTest {

    private Context context;
    private SchedulerDbHelper dbHelper;
    private ExamDao examDao;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
        dbHelper = new SchedulerDbHelper(context);
        examDao = new ExamDao(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(SchedulerContract.DATABASE_NAME);
    }

    @Test
    public void crudOperations_withLocation_workCorrectly() {
        // 1. Insert with location
        Exam created = new Exam(
                "UTS Pemrograman Bergerak",
                "2026-11-18 09:00",
                "Pemrograman Bergerak",
                "Gedung A Ruang 201",
                false
        );
        examDao.addExam(created);
        assertTrue(created.getId() > 0);

        // 2. Read by ID & Read All
        Exam fetched = examDao.getExamById(created.getId());
        assertNotNull(fetched);
        assertEquals(created.getId(), fetched.getId());
        assertEquals("UTS Pemrograman Bergerak", fetched.getName());
        assertEquals("2026-11-18 09:00", fetched.getDateTime());
        assertEquals("Pemrograman Bergerak", fetched.getCourse());
        assertEquals("Gedung A Ruang 201", fetched.getLocation());
        assertFalse(fetched.isCompleted());

        List<Exam> allExams = examDao.getAllExams();
        assertEquals(1, allExams.size());
        assertEquals(created.getId(), allExams.get(0).getId());
        assertEquals("Gedung A Ruang 201", allExams.get(0).getLocation());

        // 3. Update including location and isCompleted
        fetched.setName("UAS Pemrograman Bergerak");
        fetched.setDateTime("2026-12-20 13:00");
        fetched.setCourse("Mobile Computing");
        fetched.setLocation("Lab Komputer 3");
        fetched.setCompleted(true);
        assertTrue(examDao.updateExam(fetched));

        Exam updated = examDao.getExamById(created.getId());
        assertNotNull(updated);
        assertEquals("UAS Pemrograman Bergerak", updated.getName());
        assertEquals("2026-12-20 13:00", updated.getDateTime());
        assertEquals("Mobile Computing", updated.getCourse());
        assertEquals("Lab Komputer 3", updated.getLocation());
        assertTrue(updated.isCompleted());

        // Update non-existent ID returns false
        Exam missing = new Exam(99999L, "X", "2026-12-01 12:00", "MK", "Ruang 1", false);
        assertFalse(examDao.updateExam(missing));

        // 4. Delete
        assertTrue(examDao.deleteExam(created.getId()));
        assertNull(examDao.getExamById(created.getId()));
        assertTrue(examDao.getAllExams().isEmpty());

        // Delete non-existent ID returns false
        assertFalse(examDao.deleteExam(created.getId()));
    }

    @Test
    public void crudOperations_withNullAndEmptyLocation_workSafely() {
        Exam nullLocationExam = new Exam(
                "Kuis Basis Data",
                "2026-11-22 10:00",
                "Basis Data",
                null,
                false
        );
        examDao.addExam(nullLocationExam);
        assertTrue(nullLocationExam.getId() > 0);

        Exam fetchedNull = examDao.getExamById(nullLocationExam.getId());
        assertNotNull(fetchedNull);
        assertNull(fetchedNull.getLocation());

        Exam emptyLocationExam = new Exam(
                "Kuis Jaringan",
                "2026-11-25 14:00",
                "Jaringan Komputer",
                "",
                false
        );
        examDao.addExam(emptyLocationExam);
        assertTrue(emptyLocationExam.getId() > 0);

        Exam fetchedEmpty = examDao.getExamById(emptyLocationExam.getId());
        assertNotNull(fetchedEmpty);
        assertEquals("", fetchedEmpty.getLocation());

        // Update location from empty to filled, then back to null
        fetchedEmpty.setLocation("Aula Barat");
        assertTrue(examDao.updateExam(fetchedEmpty));
        assertEquals("Aula Barat", examDao.getExamById(emptyLocationExam.getId()).getLocation());

        fetchedEmpty.setLocation(null);
        assertTrue(examDao.updateExam(fetchedEmpty));
        assertNull(examDao.getExamById(emptyLocationExam.getId()).getLocation());
    }

    @Test
    public void setExamCompleted_persistsStatusCorrectly() {
        Exam item = new Exam(
                "Ujian Tengah Semester",
                "2026-11-15 08:00",
                "Algoritma",
                "Ruang B-102",
                false
        );
        examDao.addExam(item);
        long id = item.getId();
        assertTrue(id > 0);

        // Set completed = true
        assertTrue(examDao.setExamCompleted(id, true));
        Exam completed = examDao.getExamById(id);
        assertNotNull(completed);
        assertTrue(completed.isCompleted());

        // Set completed = false
        assertTrue(examDao.setExamCompleted(id, false));
        Exam uncompleted = examDao.getExamById(id);
        assertNotNull(uncompleted);
        assertFalse(uncompleted.isCompleted());

        // Non-existent ID returns false
        assertFalse(examDao.setExamCompleted(99999L, true));
    }

    @Test
    public void getExams_filtersAndSortsCorrectly() {
        examDao.addExam(new Exam("UTS Zebra", "2026-11-20 09:00", "Basis Data", "R1", true));
        examDao.addExam(new Exam("UTS Alpha", "2026-11-10 09:00", "Pemrograman", "R2", false));
        examDao.addExam(new Exam("UTS Beta", "2026-11-15 09:00", "Algoritma", "R3", false));

        // Filter INCOMPLETE, sort DATE
        List<Exam> incompleteByDate = examDao.getExams(
                ItemSorter.FilterOption.INCOMPLETE, ItemSorter.SortOption.DATE);
        assertEquals(2, incompleteByDate.size());
        assertEquals("UTS Alpha", incompleteByDate.get(0).getName());
        assertEquals("UTS Beta", incompleteByDate.get(1).getName());

        // Filter COMPLETED
        List<Exam> completed = examDao.getExams(
                ItemSorter.FilterOption.COMPLETED, ItemSorter.SortOption.DATE);
        assertEquals(1, completed.size());
        assertEquals("UTS Zebra", completed.get(0).getName());

        // Filter ALL, sort NAME
        List<Exam> allByName = examDao.getExams(
                ItemSorter.FilterOption.ALL, ItemSorter.SortOption.NAME);
        assertEquals(3, allByName.size());
        assertEquals("UTS Alpha", allByName.get(0).getName());
        assertEquals("UTS Beta", allByName.get(1).getName());
        assertEquals("UTS Zebra", allByName.get(2).getName());

        // Filter ALL, sort COURSE
        List<Exam> allByCourse = examDao.getExams(
                ItemSorter.FilterOption.ALL, ItemSorter.SortOption.COURSE);
        assertEquals(3, allByCourse.size());
        assertEquals("Algoritma", allByCourse.get(0).getCourse());
        assertEquals("Basis Data", allByCourse.get(1).getCourse());
        assertEquals("Pemrograman", allByCourse.get(2).getCourse());
    }
}
