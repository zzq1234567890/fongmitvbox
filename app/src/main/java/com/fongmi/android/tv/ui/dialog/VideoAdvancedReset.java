package com.fongmi.android.tv.ui.dialog;

import androidx.annotation.Nullable;
import androidx.media3.common.DolbyVisionOutputPolicy;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.decoder.ffmpeg.FfmpegMotionInterpolationController;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.mpvplayer.MpvPlayer;

import com.fongmi.android.tv.player.PlayerManager;
import com.fongmi.android.tv.setting.OutputSetting;
import com.fongmi.android.tv.setting.OutputSetting.Anime4kMode;
import com.google.common.util.concurrent.AsyncCallable;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

final class VideoAdvancedReset {

    private final PlayerManager player;
    @Nullable private final Player source;
    @Nullable private final MediaItem mediaItem;
    @Nullable private final MpvPlayer mpv;

    VideoAdvancedReset(PlayerManager player, @Nullable Player source) {
        this.player = player;
        this.source = source;
        this.mediaItem = source == null ? null : source.getCurrentMediaItem();
        this.mpv = source instanceof MpvPlayer mpvPlayer ? mpvPlayer : null;
    }

    ListenableFuture<Void> apply(Executor executor) {
        List<AsyncCallable<Void>> steps = List.of(
                this::resetSdrOutput, this::resetMotion, this::resetAnime4k,
                this::resetMpvDirectOutput, this::resetMpvGpuOutput,
                this::resetTunneling, this::resetDeinterlacing, this::resetDolbyVision, this::resetExoVulkan);
        ListenableFuture<Void> result = Futures.immediateVoidFuture();
        for (AsyncCallable<Void> step : steps) result = Futures.transformAsync(result, unused -> isCurrent() ? step.call() : Futures.immediateCancelledFuture(), executor);
        return result;
    }

    private boolean isCurrent() {
        return !player.isReleased() && source == player.getVideoSettingEventSource() && (source == null || Objects.equals(mediaItem, source.getCurrentMediaItem()));
    }

    private ListenableFuture<Void> resetSdrOutput() {
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetMotion() {
        FfmpegMotionInterpolationController exo = player.getExoMotionController();
        if (exo != null && exo.getTargetFps() != 0) return saveMotionReset(exo.setTargetFps(0));
        OutputSetting.putMotion(0);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> saveMotionReset(ListenableFuture<Void> change) {
        return Futures.transform(change, unused -> {
            OutputSetting.putMotion(0);
            return null;
        }, MoreExecutors.directExecutor());
    }

    private ListenableFuture<Void> resetAnime4k() {
        if (OutputSetting.getMpvAnime4kMode() == Anime4kMode.OFF) return Futures.immediateVoidFuture();
        if (mpv != null) return player.setMpvAnime4k(source, Anime4kMode.OFF);
        OutputSetting.putMpvAnime4kMode(Anime4kMode.OFF);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetMpvDirectOutput() {
        if (!OutputSetting.isMpvDirectVideoOutput()) return Futures.immediateVoidFuture();
        OutputSetting.putMpvDirectVideoOutput(false);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetMpvGpuOutput() {
        if (!OutputSetting.isMpvGpuNext() && !OutputSetting.isMpvVulkan()) return Futures.immediateVoidFuture();
        boolean applyToPlayer = false;
        ListenableFuture<Void> change = Futures.immediateVoidFuture();
        return Futures.transform(change, unused -> {
            OutputSetting.putMpvGpuNext(false);
            if (!(source instanceof ExoPlayer)) OutputSetting.putMpvVulkan(false);
            if (applyToPlayer && isCurrent()) player.refreshVideoSetting();
            return null;
        }, MoreExecutors.directExecutor());
    }

    private ListenableFuture<Void> resetExoVulkan() {
        if (source instanceof ExoPlayer && OutputSetting.isMpvVulkan()) OutputSetting.putMpvVulkan(false);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetTunneling() {
        if (player.canSetTunneling()) player.setTunnelingEnabled(false);
        else OutputSetting.putTunnel(false);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetDeinterlacing() {
        if (source instanceof ExoPlayer && player.isExoDeinterlacingEnabled()) player.setExoDeinterlacing(source, false);
        return Futures.immediateVoidFuture();
    }

    private ListenableFuture<Void> resetDolbyVision() {
        if (OutputSetting.getDolbyVisionOutputPolicy() == DolbyVisionOutputPolicy.AUTO) return Futures.immediateVoidFuture();
        if (source != null) return player.setDolbyVisionOutputPolicy(source, DolbyVisionOutputPolicy.AUTO);
        OutputSetting.putDolbyVisionOutputPolicy(DolbyVisionOutputPolicy.AUTO);
        return Futures.immediateVoidFuture();
    }
}
