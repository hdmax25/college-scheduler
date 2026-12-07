package com.example.myapplication.data.remote;

import com.example.myapplication.model.Assignment;
import com.example.myapplication.model.CourseClass;
import com.example.myapplication.model.Exam;
import com.example.myapplication.model.WorkTask;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Kontrak endpoint REST API menggunakan Retrofit untuk entitas
 * {@code classes}, {@code assignments}, {@code exams}, dan {@code tasks}.
 */
public interface ApiService {

    // ==========================================
    // CLASSES
    // ==========================================

    @GET("classes")
    Call<List<CourseClass>> getClasses();

    @POST("classes")
    Call<CourseClass> createClass(@Body CourseClass courseClass);

    @PUT("classes/{id}")
    Call<CourseClass> updateClass(@Path("id") long id, @Body CourseClass courseClass);

    @DELETE("classes/{id}")
    Call<Void> deleteClass(@Path("id") long id);

    // ==========================================
    // ASSIGNMENTS
    // ==========================================

    @GET("assignments")
    Call<List<Assignment>> getAssignments();

    @POST("assignments")
    Call<Assignment> createAssignment(@Body Assignment assignment);

    @PUT("assignments/{id}")
    Call<Assignment> updateAssignment(@Path("id") long id, @Body Assignment assignment);

    @DELETE("assignments/{id}")
    Call<Void> deleteAssignment(@Path("id") long id);

    // ==========================================
    // EXAMS
    // ==========================================

    @GET("exams")
    Call<List<Exam>> getExams();

    @POST("exams")
    Call<Exam> createExam(@Body Exam exam);

    @PUT("exams/{id}")
    Call<Exam> updateExam(@Path("id") long id, @Body Exam exam);

    @DELETE("exams/{id}")
    Call<Void> deleteExam(@Path("id") long id);

    // ==========================================
    // TASKS (WorkTask)
    // ==========================================

    @GET("tasks")
    Call<List<WorkTask>> getTasks();

    @POST("tasks")
    Call<WorkTask> createTask(@Body WorkTask task);

    @PUT("tasks/{id}")
    Call<WorkTask> updateTask(@Path("id") long id, @Body WorkTask task);

    @DELETE("tasks/{id}")
    Call<Void> deleteTask(@Path("id") long id);

    // ==========================================
    // SYNC SNAPSHOT (Opsional untuk BE-09)
    // ==========================================

    @POST("sync")
    Call<SyncResponse> syncAll(@Body SyncResponse payload);
}
