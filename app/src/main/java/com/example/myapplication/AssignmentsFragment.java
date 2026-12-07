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

import com.example.myapplication.adapter.AssignmentAdapter;
import com.example.myapplication.data.InMemoryRepository;
import com.example.myapplication.model.Assignment;
import com.example.myapplication.util.ConfirmDialog;
import com.example.myapplication.util.DbExecutor;
import com.example.myapplication.util.ItemSorter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Fragment untuk menampilkan daftar Tugas dengan kontrol pengurutan (Sort), penyaringan (Filter),
 * dan penghapusan dengan dialog konfirmasi (BR-2).
 * Sesuai panduan FE-06, FE-09, dan FE-10.
 */
public class AssignmentsFragment extends Fragment {

    private RecyclerView recyclerView;
    private View layoutEmptyAssignments;
    private View layoutEmptyFilter;
    private FloatingActionButton fabAddAssignment;
    private View btnEmptyAddAssignment;
    private View btnResetFilter;

    private Chip chipSort;
    private ChipGroup chipGroupFilter;

    private AssignmentAdapter adapter;

    private static final String KEY_SORT_OPTION = "key_sort_option";
    private static final String KEY_FILTER_OPTION = "key_filter_option";

    private ItemSorter.SortOption currentSort = ItemSorter.SortOption.DATE;
    private ItemSorter.FilterOption currentFilter = ItemSorter.FilterOption.ALL;

    private final ActivityResultLauncher<Intent> itemFormLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadAssignments();
                }
            }
    );

    public AssignmentsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_assignments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view_assignments);
        layoutEmptyAssignments = view.findViewById(R.id.layout_empty_assignments);
        layoutEmptyFilter = view.findViewById(R.id.layout_empty_filter_assignment);
        fabAddAssignment = view.findViewById(R.id.fab_add_assignment);
        btnEmptyAddAssignment = view.findViewById(R.id.btn_empty_add_assignment);
        btnResetFilter = view.findViewById(R.id.btn_reset_filter_assignment);

        chipSort = view.findViewById(R.id.chip_sort_assignment);
        chipGroupFilter = view.findViewById(R.id.chip_group_filter_assignment);

        restoreSortAndFilterState(savedInstanceState);
        setupRecyclerView();
        setupSortAndFilterControls();
        setupListeners();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SORT_OPTION, currentSort.name());
        outState.putString(KEY_FILTER_OPTION, currentFilter.name());
    }

    private void restoreSortAndFilterState(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        String savedSort = savedInstanceState.getString(KEY_SORT_OPTION);
        if (savedSort != null) {
            try {
                currentSort = ItemSorter.SortOption.valueOf(savedSort);
            } catch (IllegalArgumentException ignored) {
                currentSort = ItemSorter.SortOption.DATE;
            }
        }
        String savedFilter = savedInstanceState.getString(KEY_FILTER_OPTION);
        if (savedFilter != null) {
            try {
                currentFilter = ItemSorter.FilterOption.valueOf(savedFilter);
            } catch (IllegalArgumentException ignored) {
                currentFilter = ItemSorter.FilterOption.ALL;
            }
        }
    }

    private void setupRecyclerView() {
        adapter = new AssignmentAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Menangani perubahan status selesai (checkbox)
        adapter.setOnStatusChangeListener((assignment, isCompleted) -> {
            DbExecutor.runAsync(
                    () -> InMemoryRepository.getInstance().setAssignmentCompleted(assignment.getId(), isCompleted),
                    updated -> {
                        if (!isAdded() || getView() == null) {
                            return;
                        }
                        loadAssignments();
                    }
            );
        });

        // Menangani klik baris (membuka ItemFormActivity dalam mode ubah)
        adapter.setOnItemClickListener(assignment -> {
            Intent intent = ItemFormActivity.newIntent(
                    requireContext(),
                    ItemFormActivity.TYPE_ASSIGNMENT,
                    assignment.getId()
            );
            itemFormLauncher.launch(intent);
        });

        // Mode Hapus: tekan lama memunculkan dialog konfirmasi (BR-2)
        adapter.setOnItemLongClickListener(assignment -> {
            ConfirmDialog.showDeleteItem(requireContext(), assignment.getName(), () -> {
                DbExecutor.runAsync(
                        () -> InMemoryRepository.getInstance().deleteAssignment(assignment.getId()),
                        deleted -> {
                            if (!isAdded() || getView() == null) {
                                return;
                            }
                            Toast.makeText(requireContext(), R.string.msg_assignment_deleted, Toast.LENGTH_SHORT).show();
                            loadAssignments();
                        }
                );
            });
        });
    }

    private void setupSortAndFilterControls() {
        updateSortChipText();
        syncFilterChipSelection();

        chipSort.setOnClickListener(v -> showSortDialog());

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_filter_incomplete_assignment)) {
                currentFilter = ItemSorter.FilterOption.INCOMPLETE;
            } else if (checkedIds.contains(R.id.chip_filter_completed_assignment)) {
                currentFilter = ItemSorter.FilterOption.COMPLETED;
            } else {
                currentFilter = ItemSorter.FilterOption.ALL;
            }
            loadAssignments();
        });

        btnResetFilter.setOnClickListener(v -> {
            chipGroupFilter.check(R.id.chip_filter_all_assignment);
        });
    }

    private void syncFilterChipSelection() {
        if (currentFilter == ItemSorter.FilterOption.INCOMPLETE) {
            chipGroupFilter.check(R.id.chip_filter_incomplete_assignment);
        } else if (currentFilter == ItemSorter.FilterOption.COMPLETED) {
            chipGroupFilter.check(R.id.chip_filter_completed_assignment);
        } else {
            chipGroupFilter.check(R.id.chip_filter_all_assignment);
        }
    }

    private void showSortDialog() {
        String[] options = new String[]{
                getString(R.string.sort_by_name),
                getString(R.string.sort_by_due_date),
                getString(R.string.sort_by_course)
        };

        int checkedItem = 1; // Default DATE
        if (currentSort == ItemSorter.SortOption.NAME) {
            checkedItem = 0;
        } else if (currentSort == ItemSorter.SortOption.COURSE) {
            checkedItem = 2;
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.sort_title)
                .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                    if (which == 0) {
                        currentSort = ItemSorter.SortOption.NAME;
                    } else if (which == 1) {
                        currentSort = ItemSorter.SortOption.DATE;
                    } else if (which == 2) {
                        currentSort = ItemSorter.SortOption.COURSE;
                    }
                    updateSortChipText();
                    loadAssignments();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void updateSortChipText() {
        String label;
        if (currentSort == ItemSorter.SortOption.NAME) {
            label = getString(R.string.sort_by_name);
        } else if (currentSort == ItemSorter.SortOption.COURSE) {
            label = getString(R.string.sort_by_course);
        } else {
            label = getString(R.string.sort_by_due_date);
        }
        chipSort.setText(getString(R.string.sort_chip_format, label));
    }

    private void setupListeners() {
        View.OnClickListener addClickListener = v -> {
            Intent intent = ItemFormActivity.newIntent(
                    requireContext(),
                    ItemFormActivity.TYPE_ASSIGNMENT,
                    -1
            );
            itemFormLauncher.launch(intent);
        };

        fabAddAssignment.setOnClickListener(addClickListener);
        btnEmptyAddAssignment.setOnClickListener(addClickListener);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAssignments();
    }

    /**
     * Memuat daftar tugas dari repository, menerapkan urut dan filter,
     * serta menangani perbedaan kondisi: daftar tampil vs belum ada data vs hasil filter kosong.
     */
    public void loadAssignments() {
        final ItemSorter.FilterOption filterSnapshot = currentFilter;
        final ItemSorter.SortOption sortSnapshot = currentSort;

        DbExecutor.runAsync(
                () -> {
                    List<Assignment> rawList = InMemoryRepository.getInstance().getAllAssignments();
                    List<Assignment> displayList = rawList.isEmpty()
                            ? rawList
                            : ItemSorter.filterAndSortAssignments(rawList, filterSnapshot, sortSnapshot);
                    return new AssignmentLoadResult(rawList.isEmpty(), displayList);
                },
                result -> {
                    if (!isAdded() || getView() == null) {
                        return;
                    }
                    if (result.isRepoEmpty) {
                        // Kondisi 1: Belum ada data sama sekali di repository
                        recyclerView.setVisibility(View.GONE);
                        layoutEmptyAssignments.setVisibility(View.VISIBLE);
                        layoutEmptyFilter.setVisibility(View.GONE);
                        adapter.setAssignments(result.displayList);
                        return;
                    }

                    layoutEmptyAssignments.setVisibility(View.GONE);

                    if (result.displayList.isEmpty()) {
                        // Kondisi 2: Ada data di repository, tetapi tidak ada yang cocok dengan filter aktif
                        recyclerView.setVisibility(View.GONE);
                        layoutEmptyFilter.setVisibility(View.VISIBLE);
                        adapter.setAssignments(result.displayList);
                    } else {
                        // Kondisi 3: Ada item yang cocok ditampilkan
                        recyclerView.setVisibility(View.VISIBLE);
                        layoutEmptyFilter.setVisibility(View.GONE);
                        adapter.setAssignments(result.displayList);
                    }
                }
        );
    }

    private static final class AssignmentLoadResult {
        final boolean isRepoEmpty;
        final List<Assignment> displayList;

        AssignmentLoadResult(boolean isRepoEmpty, List<Assignment> displayList) {
            this.isRepoEmpty = isRepoEmpty;
            this.displayList = displayList;
        }
    }
}
