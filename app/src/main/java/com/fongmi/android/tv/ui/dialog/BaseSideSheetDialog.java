package com.fongmi.android.tv.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDialogFragment;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.utils.ResUtil;
import com.fongmi.android.tv.utils.Util;
import com.google.android.material.sidesheet.SideSheetDialog;

public abstract class BaseSideSheetDialog extends AppCompatDialogFragment {

    static final int MAX_WIDTH_DP = 420;

    private float widthRatio;

    private final PlaybackSheetAppearance appearance = new PlaybackSheetAppearance(this, this::updatesSheetPresentation, this::usesSideSheet);
    private final DialogHostLayout hostLayout = new DialogHostLayout(this::applySheetWidth);

    protected abstract ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    protected int getWidth(View host) {
        return widthRatio > 0 ? (int) (host.getWidth() * widthRatio) : getDefaultWidth(host);
    }

    protected void setWidth(float ratio) {
        widthRatio = ratio;
        updateSheetSize();
    }

    protected int getSideSheetWidth(View host) {
        return getWidth(host);
    }

    protected boolean followsPlaybackTheme() {
        return false;
    }

    protected boolean allowsSheetDragging() {
        return false;
    }

    protected boolean updatesSheetPresentation() {
        return false;
    }

    protected boolean usesSideSheet() {
        return true;
    }

    protected void updateSheetSize() {
        hostLayout.update();
    }

    protected void updateWidth() {
        updateSheetSize();
    }

    protected SideSheetDialog createSideSheet(int theme) {
        return new SideSheetDialog(requireContext(), theme);
    }

    final void refreshSheetAppearance() {
        appearance.schedule();
    }

    protected final boolean isRebuildingSheet() {
        return appearance.isRebuilding();
    }

    static int getDefaultWidth(View host) {
        return Math.min(ResUtil.dp2px(host.getContext(), 420), host.getWidth() / 2);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return createDialog(this);
    }

    static SideSheetDialog createDialog(Fragment fragment) {
        SideSheetDialog dialog = new SideSheetDialog(fragment.requireContext()) {
            @Override
            public boolean onKeyDown(int keyCode, @NonNull KeyEvent event) {
                if (!isEscapeKey(keyCode, event)) return super.onKeyDown(keyCode, event);
                event.startTracking();
                return true;
            }

            @Override
            public boolean onKeyUp(int keyCode, @NonNull KeyEvent event) {
                if (!isEscapeKey(keyCode, event) || !event.isTracking() || event.isCanceled()) return super.onKeyUp(keyCode, event);
                getOnBackPressedDispatcher().onBackPressed();
                return true;
            }
        };
        dialog.getBehavior().setDraggable(false);
        Window window = dialog.getWindow();
        if (window == null) return dialog;
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Util.isFullscreen(fragment.getActivity())) {
            dialog.setFitsSystemWindows(false);
            Util.hideSystemUI(window);
        }
        return dialog;
    }

    private static boolean isEscapeKey(int keyCode, KeyEvent event) {
        return keyCode == KeyEvent.KEYCODE_ESCAPE && event.hasNoModifiers();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return getBinding(inflater, container).getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView();
        initEvent();
    }

    protected void initView() {
    }

    protected void initEvent() {
    }

    @Override
    public void onResume() {
        super.onResume();
        appearance.schedule();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration config) {
        super.onConfigurationChanged(config);
        appearance.schedule();
    }

    @Override
    public void onStart() {
        super.onStart();
        hostLayout.start(requireActivity());
    }

    @Override
    public void onStop() {
        hostLayout.stop();
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        appearance.cancel();
        super.onDestroyView();
    }

    private void applySheetWidth(View host) {
        setWidth((SideSheetDialog) requireDialog(), getWidth(host));
    }

    static void setWidth(SideSheetDialog dialog, int width) {
        FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.m3_side_sheet);
        if (sheet == null) return;
        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        if (params.width == width) return;
        params.width = width;
        sheet.setLayoutParams(params);
    }
}
