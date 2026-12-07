package com.example.myapplication.data.remote;

import com.example.myapplication.model.Assignment;
import com.example.myapplication.model.CourseClass;
import com.example.myapplication.model.Exam;
import com.example.myapplication.model.WorkTask;

import java.util.List;

/**
 * DTO wrapper untuk payload maupun respons sinkronisasi Web Service.
 */
public class SyncResponse {

    private boolean success;
    private String message;
    private List<CourseClass> classes;
    private List<Assignment> assignments;
    private List<Exam> exams;
    private List<WorkTask> tasks;

    public SyncResponse() {
    }

    public SyncResponse(
            boolean success,
            String message,
            List<CourseClass> classes,
            List<Assignment> assignments,
            List<Exam> exams,
            List<WorkTask> tasks
    ) {
        this.success = success;
        this.message = message;
        this.classes = classes;
        this.assignments = assignments;
        this.exams = exams;
        this.tasks = tasks;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<CourseClass> getClasses() {
        return classes;
    }

    public void setClasses(List<CourseClass> classes) {
        this.classes = classes;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<Assignment> assignments) {
        this.assignments = assignments;
    }

    public List<Exam> getExams() {
        return exams;
    }

    public void setExams(List<Exam> exams) {
        this.exams = exams;
    }

    public List<WorkTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<WorkTask> tasks) {
        this.tasks = tasks;
    }
}
