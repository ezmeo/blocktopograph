package com.mithrilmania.blocktopograph.map.edit;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.mithrilmania.blocktopograph.R;
import com.mithrilmania.blocktopograph.map.MapFragment;
import com.mithrilmania.blocktopograph.minecraft.Biome;
import com.mithrilmania.blocktopograph.minecraft.block.BlockRegistry;
import com.mithrilmania.blocktopograph.minecraft.block.LegacyBlockRepr;
import com.mithrilmania.blocktopograph.minecraft.block.ListingBlock;
import com.mithrilmania.blocktopograph.util.UiUtil;

import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SelectionBasedContextFreeEditTask {
    @NonNull
    private final EditFunction mFunction;

    @Nullable
    private final Bundle mArgs;

    @NonNull
    private final WeakReference<MapFragment> mOwner;

    @NonNull
    private final BlockRegistry registry;

    private final AlertDialog mWaitDialog;

    final ExecutorService executor_service = Executors.newFixedThreadPool(4);

    public void execute(RectEditTarget target){
        Handler main_thread = new Handler(Looper.getMainLooper());
        executor_service.submit(() ->{
            main_thread.post(this::onPreExecute);
            EditResultCode code = doInBackground(target);
            Runnable r = (()-> onPostExecute(code));
            main_thread.post(r);
        });

        executor_service.close();
    }
    public SelectionBasedContextFreeEditTask(
            @NonNull EditFunction func, @Nullable Bundle args, @NonNull MapFragment owner,
            @NonNull BlockRegistry registry) {
        mFunction = func;
        mArgs = args;
        this.registry = registry;
        mOwner = new WeakReference<>(owner);
        Activity activity= owner.getActivity();
        if (mOwner.get() == null || activity == null) {mWaitDialog = null;}
        else {mWaitDialog = UiUtil.buildProgressWaitDialog(
                activity, R.string.general_please_wait, this::onCancel
        );}
    }


    protected void onPreExecute() {
        MapFragment owner = mOwner.get();
        if (mOwner.get() == null || owner.getActivity() == null) return;
        mWaitDialog.show();
        owner.world.setHaveBackgroundJob(this, true);
    }


    protected EditResultCode doInBackground(EditTarget... editTargets) {
        switch (mFunction) {
            case LAMPSHADE: {
                SnrConfig cfg = new SnrConfig();
                cfg.searchMode = 2;
                cfg.placeMode = 1;
                cfg.searchBlockMain = new SnrConfig.SearchConditionBlock(ListingBlock.B_50_TORCH);
                cfg.placeBlockMain = registry.createBlock(LegacyBlockRepr.B_20_0_GLASS);
                cfg.ignoreSubId = true;
                return doSnr(cfg, editTargets);
            }
            case SNR: {
                Serializable ser;
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
                    if (mArgs == null || !((ser = mArgs.getSerializable(SearchAndReplaceFragment.CONFIG)) instanceof SnrConfig))
                        return EditResultCode.GENERAL_FAILURE;
                } else {
                    if(mArgs == null || ((ser = mArgs.getSerializable(SearchAndReplaceFragment.CONFIG, SnrConfig.class)) == null)) return EditResultCode.GENERAL_FAILURE;
                }
                return doSnr((SnrConfig) ser, editTargets);
            }
            case DCHUNK:
                return doDchunk(editTargets);
            case CHBIOME: {
                Serializable serFrom, serTo;
                if (mArgs == null || !((serTo = mArgs.getSerializable(ChBiomeFragment.KEY_TO)) instanceof Biome))
                    return EditResultCode.GENERAL_FAILURE;
                serFrom = mArgs.getSerializable(ChBiomeFragment.KEY_FROM);
                return doChBiome(serFrom instanceof Biome ? (Biome) serFrom : null, (Biome) serTo, editTargets);
            }
        }
        return null;
    }

    private EditResultCode doSnr(SnrConfig cfg, @NonNull EditTarget... editTargets) {
        SnrEdit edit = new SnrEdit(cfg);
        for (EditTarget editTarget : editTargets) {
            editTarget.setMaxError(Integer.MAX_VALUE);
            editTarget.forEachXyz(edit);
        }
        return EditResultCode.SUCCESS;
    }

    private EditResultCode doDchunk(@NonNull EditTarget... editTargets) {
        DchunkEdit edit = new DchunkEdit();
        for (EditTarget editTarget : editTargets) {
            editTarget.setMaxError(Integer.MAX_VALUE);
            editTarget.forEachChunk(edit);
        }
        return EditResultCode.SUCCESS;
    }

    private EditResultCode doChBiome(@Nullable Biome from, @NonNull Biome to,
                                     @NonNull EditTarget... editTargets) {
        ChBiomeEdit edit = new ChBiomeEdit(from, to);
        for (EditTarget editTarget : editTargets) {
            editTarget.setMaxError(Integer.MAX_VALUE);
            editTarget.forEachXz(edit);
        }
        return EditResultCode.SUCCESS;
    }

    private void onCancel(DialogInterface dialogInterface) {
        executor_service.close();
        mWaitDialog.dismiss();
        MapFragment owner;
        if ((owner = mOwner.get()) != null)
            owner.world.setHaveBackgroundJob(this, false);
    }


    protected void onPostExecute(@Nullable EditResultCode editResultCode) {
        if (mWaitDialog != null) {
            mWaitDialog.dismiss();
        }
        MapFragment owner = mOwner.get();
        Activity activity;
        if (owner != null && (activity = owner.getActivity()) != null) {
            owner.world.setHaveBackgroundJob(this, false);
            if (editResultCode == null)
                return;
            switch (editResultCode) {
                case SUCCESS:
                    Toast.makeText(activity, R.string.general_done, Toast.LENGTH_SHORT).show();
                    owner.refreshAfterEdit();
                    break;
                case DB_ERROR:
                default:
                    Toast.makeText(activity, R.string.general_failed, Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    }
}
