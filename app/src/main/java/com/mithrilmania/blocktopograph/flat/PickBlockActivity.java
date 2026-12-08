package com.mithrilmania.blocktopograph.flat;

import android.content.Intent;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mithrilmania.blocktopograph.R;
import com.mithrilmania.blocktopograph.minecraft.block.ListingBlock;
import com.mithrilmania.blocktopograph.databinding.DialogPickBlockBinding;
import com.mithrilmania.blocktopograph.databinding.ItemPickBlockBinding;
import com.mithrilmania.blocktopograph.util.UiUtil;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PickBlockActivity extends AppCompatActivity {

    public static final String EXTRA_KEY_BLOCK = "block";
    private DialogPickBlockBinding mBinding;
    private LinearLayoutManager mListManager;
    private MeowAdapter mAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBinding = DataBindingUtil.setContentView(this, R.layout.dialog_pick_block);

        RecyclerView list = mBinding.list;
        mListManager = new LinearLayoutManager(this);
        list.setLayoutManager(mListManager);
        mAdapter = new MeowAdapter(getAssets());
        list.setAdapter(mAdapter);
        setResult(RESULT_CANCELED);

        mBinding.text.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                new update_list_task(PickBlockActivity.this).execute();
            }
        });

        new update_list_task(PickBlockActivity.this).execute();
    }

    private static class update_list_task {
        private final WeakReference<PickBlockActivity> thiz;
        private String keyword;
        private int index1, index2;
        private update_list_task(PickBlockActivity thiz){this.thiz = new WeakReference<>(thiz);}

        protected void pre_task() {
            PickBlockActivity activity = thiz.get();
            if (activity == null) return;
            keyword = activity.mBinding.text.getText().toString();

            //Save for restoring.
            index1 = activity.mListManager.findFirstVisibleItemPosition();
            index2 = activity.mListManager.findLastVisibleItemPosition();
            if (index2 <= index1) index2 = index1;
        }

        protected void run_background_task() {
            PickBlockActivity activity = thiz.get();
            if (activity == null) return;
            List<ListingBlock> list = activity.mAdapter.getListControl();

            //Backup all candidates.
            ListingBlock[] olds = null;
            if (index1 >= 0) {
                olds = new ListingBlock[index2 - index1 + 1];
                for (int i = index1, limit = list.size(); i < olds.length && i < limit; i++) {
                    olds[i] = list.get(i);
                }
            }
            //Reset.
            list.clear();

            //Restore.
            String text = keyword;
            int num;
            try {
                num = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                num = -1;
            }
            for (ListingBlock b : ListingBlock.values())
                if (b.getLegacy_id() == num ||
                        (b.getIdentifier().contains(text)) ||
                        (b.getName(activity).contains(text)))
                    list.add(b);
            int position = -1;
            if (olds != null) for (ListingBlock b : olds) {
                int i = list.indexOf(b);
                if (i != -1) {
                    position = i;
                    break;
                }
            }
            index1 = position;
        }

        protected void post_task() {
            PickBlockActivity activity = thiz.get();
            if (activity == null) return;
            activity.mAdapter.notifyDataSetChanged();
            if (index1 >= 0) activity.mListManager.scrollToPosition(index1);
        }

        final ExecutorService executor_service = Executors.newFixedThreadPool(2);

        public void execute(){

            executor_service.execute(() -> {
                Handler ui_thread = new Handler(Looper.getMainLooper());
                pre_task();
                run_background_task();
                ui_thread.post(this::post_task);
            });


            executor_service.shutdown();
        }
    }

    private class MeowAdapter extends RecyclerView.Adapter<MeowAdapter.MeowHolder> {

        private final List<ListingBlock> mBlocks;

        @NonNull
        private final AssetManager assMan;

        private MeowAdapter(@NonNull AssetManager assMan) {
            mBlocks = new ArrayList<>(512);
            this.assMan = assMan;
        }

        @NonNull
        @Override
        public MeowHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            ItemPickBlockBinding binding = DataBindingUtil.inflate(
                    getLayoutInflater(), R.layout.item_pick_block, mBinding.list, false);
            View root = binding.getRoot();
            MeowHolder holder = new MeowHolder(root);
            holder.binding = binding;
            root.setOnClickListener(v -> {
                //UiUtil.toast(PickBlockActivity.this,""+i);
                setResult(RESULT_OK, new Intent()
                        .putExtra(EXTRA_KEY_BLOCK, holder.binding.getBlock()));//;(KnownBlockRepr) v.getTag()));
                finish();
            });
            return holder;
        }

        @Override
        public void onBindViewHolder(@NonNull MeowHolder meowHolder, int i) {
            ListingBlock block = mBlocks.get(i);
            ItemPickBlockBinding binding = meowHolder.binding;
            binding.setBlock(block);
            //binding.getRoot().setTag(block);
            binding.icon.setImageBitmap(block.getIcon(assMan));
            UiUtil.blendBlockColor(binding.getRoot(), block);
        }

        @Override
        public int getItemCount() {
            return mBlocks.size();
        }

        List<ListingBlock> getListControl() {
            return mBlocks;
        }

        static class MeowHolder extends RecyclerView.ViewHolder {

            ItemPickBlockBinding binding;

            MeowHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

    }
}
