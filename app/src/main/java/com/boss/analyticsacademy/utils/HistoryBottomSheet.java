package com.boss.analyticsacademy.utils;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.HistoryAdapter;
import com.boss.analyticsacademy.model.HistoryItem;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

public class HistoryBottomSheet extends BottomSheetDialogFragment {

    private List<HistoryItem> history;
    private OnHistoryClick listener;

    public interface OnHistoryClick {
        void onSelect(String expression);
    }

    public static HistoryBottomSheet newInstance(
            List<HistoryItem> history,
            OnHistoryClick listener) {

        HistoryBottomSheet sheet = new HistoryBottomSheet();
        sheet.history = history;
        sheet.listener = listener;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.bottom_sheet_history, container, false);

        RecyclerView rv = v.findViewById(R.id.recyclerHistory);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new HistoryAdapter(history, listener));

        return v;
    }
}
