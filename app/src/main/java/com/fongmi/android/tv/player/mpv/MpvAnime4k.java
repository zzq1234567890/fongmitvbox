package com.fongmi.android.tv.player.mpv;

import androidx.annotation.Nullable;
import androidx.media3.mpvplayer.MpvPlayer;

import com.fongmi.android.tv.setting.OutputSetting;
import com.fongmi.android.tv.setting.OutputSetting.Anime4kMode;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

/**
 * Degraded: the NewTV2 mpv AAR exposes no script API (openScript,
 * getScriptData, addScriptDataListener), so the Anime4k Lua script
 * cannot be loaded. The setting is still recorded for the UI and
 * future script-capable AARs, without touching the player.
 */
final class MpvAnime4k {

    private static final String SCRIPT = "tv_anime4k";

    MpvAnime4k(MpvPlayer player) {
    }

    static boolean isBinding(String name) {
        return name.startsWith(SCRIPT + "/");
    }

    void restore() {
    }

    @Nullable
    ListenableFuture<Void> getChange() {
        return null;
    }

    ListenableFuture<Void> setMode(Anime4kMode mode) {
        OutputSetting.putMpvAnime4kMode(mode);
        return Futures.immediateVoidFuture();
    }

    void release() {
    }
}
