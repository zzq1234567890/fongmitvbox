package com.fongmi.android.tv.ui.dialog;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.fongmi.android.tv.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

final class ServiceDialogActions {

    static MaterialAlertDialogBuilder attach(MaterialAlertDialogBuilder builder, View content, @StringRes int extra) {
        if (extra != 0) builder.setNeutralButton(extra, null);
        return builder.setView(content).setPositiveButton(R.string.translation_save, null).setNegativeButton(R.string.dialog_negative, null);
    }

    static void bind(AlertDialog dialog, View.OnClickListener save) {
        find(dialog, android.R.id.button1).setOnClickListener(save);
    }

    static TextView find(AlertDialog dialog, int id) {
        return dialog.findViewById(id);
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
}
