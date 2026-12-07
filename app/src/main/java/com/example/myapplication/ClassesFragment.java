package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.ClassAdapter;
import com.example.myapplication.data.InMemoryRepository;
import com.example.myapplication.model.CourseClass;
import com.example.myapplication.util.ConfirmDialog;
import com.example.myapplication.util.DbExecutor;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Fragment untuk menampilkan daftar Kelas.
 * Terhubung ke InMemoryRepository untuk membaca data Kelas, menampilkan kondisi kosong (empty state),
 * membuka ClassFormActivity untuk mode tambah serta ubah, dan menangani hapus dengan konfirmasi (BR-2).
 */
public class ClassesFragment extends Fragment {

    private RecyclerView recyclerView;
    private View layoutEmptyState;
    private FloatingActionButton fabAddClass;
    private View btnEmptyAddClass;
    private ClassAdapter adapter;

    private final ActivityResultLauncher<Intent> classFormLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadClasses();
                }
            }
    );

    public ClassesFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_classes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view_classes);
        layoutEmptyState = view.findViewById(R.id.layout_empty_classes);
        fabAddClass = view.findViewById(R.id.fab_add_class);
        btnEmptyAddClass = view.findViewById(R.id.btn_empty_add_class);

        setupRecyclerView();
        setupListeners();
    }

    private void setupRecyclerView() {
        adapter = new ClassAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Mode Ubah: buka form dengan menyertakan ID kelas yang dipilih
        adapter.setOnItemClickListener(courseClass -> {
            Intent intent = ClassFormActivity.newIntent(requireContext(), courseClass.getId());
            classFormLauncher.launch(intent);
        });

        // Mode Hapus: tekan lama memunculkan dialog konfirmasi (BR-2)
        adapter.setOnItemLongClickListener(courseClass -> {
            ConfirmDialog.showDeleteClass(requireContext(), courseClass.getName(), () -> {
                DbExecutor.runAsync(
                        () -> InMemoryRepository.getInstance().deleteClass(courseClass.getId()),
                        deleted -> {
                            if (!isAdded() || getView() == null) {
                                return;
                            }
                            Toast.makeText(requireContext(), R.string.msg_class_deleted, Toast.LENGTH_SHORT).show();
                            loadClasses();
                        }
                );
            });
        });
    }

    private void setupListeners() {
        View.OnClickListener addClickListener = v -> {
            // Mode Tambah: buka form dengan ID -1
            Intent intent = ClassFormActivity.newIntent(requireContext(), -1);
            classFormLauncher.launch(intent);
        };

        fabAddClass.setOnClickListener(addClickListener);
        btnEmptyAddClass.setOnClickListener(addClickListener);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadClasses();
    }

    /**
     * Memuat daftar kelas dari repository dan mengatur kondisi tampilan (daftar vs empty state).
     */
    public void loadClasses() {
        DbExecutor.runAsync(
                () -> InMemoryRepository.getInstance().getAllClasses(),
                classes -> {
                    if (!isAdded() || getView() == null) {
                        return;
                    }
                    if (classes.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        layoutEmptyState.setVisibility(View.VISIBLE);
                        adapter.setClasses(classes);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        layoutEmptyState.setVisibility(View.GONE);
                        adapter.setClasses(classes);
                    }
                }
        );
    }
}
