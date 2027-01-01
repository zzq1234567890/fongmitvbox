package com.fongmi.android.tv.ui.dialog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.DialogServiceBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

final class ServiceDialogActions {

    static MaterialAlertDialogBuilder attach(MaterialAlertDialogBuilder builder, View content, @StringRes int extra) {
        DialogServiceBinding binding = DialogServiceBinding.inflate(LayoutInflater.from(builder.getContext()));
        binding.getRoot().addView(content, 0, new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (extra == 0) binding.button3.setVisibility(View.GONE);
        else binding.button3.setText(extra);
        return builder.setView(binding.getRoot());
    }

    static void bind(AlertDialog dialog, View.OnClickListener save) {
        find(dialog, android.R.id.button1).setOnClickListener(save);
        find(dialog, android.R.id.button2).setOnClickListener(view -> dialog.dismiss());
    }

    static TextView find(AlertDialog dialog, int id) {
        View actions = dialog.findViewById(R.id.serviceActions);
        return actions == null ? dialog.findViewById(id) : actions.findViewById(id);
    }
    static MaterialAlertDialogBuilder attach(MaterialAlertDialogBuilder builder, View content, String neutral, String negative, String positive) {
        if (neutral != null && !neutral.isEmpty()) builder.setNeutralButton(neutral, null);
        if (negative != null && !negative.isEmpty()) builder.setNegativeButton(negative, null);
        if (positive != null && !positive.isEmpty()) builder.setPositiveButton(positive, null);
        return builder.setView(content);
    }

    static MaterialAlertDialogBuilder attachConfirmation(MaterialAlertDialogBuilder builder, @StringRes int positive) {
        return builder.setPositiveButton(positive, null).setNegativeButton(R.string.dialog_negative, null);
    }
    static MaterialAlertDialogBuilder attach(MaterialAlertDialogBuilder builder, View content, @StringRes int extra, @StringRes int positive) {
        DialogServiceBinding binding = DialogServiceBinding.inflate(LayoutInflater.from(builder.getContext()));
        binding.getRoot().addView(content, 0, new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (extra == 0) binding.button3.setVisibility(View.GONE);
        else binding.button3.setText(extra);
        if (positive != 0) binding.button1.setText(positive);
        return builder.setView(binding.getRoot());
    }

    static DialogServiceBinding content(LayoutInflater inflater, View content, @StringRes int extra, @StringRes int positive) {
        DialogServiceBinding binding = DialogServiceBinding.inflate(inflater);
        ViewGroup parent = (ViewGroup) content.getParent();
        if (parent != null) parent.removeView(content);
        binding.getRoot().addView(content, 0, new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (extra == 0) binding.button3.setVisibility(View.GONE);
        else binding.button3.setText(extra);
        if (positive != 0) binding.button1.setText(positive);
        return binding;
    }
}
