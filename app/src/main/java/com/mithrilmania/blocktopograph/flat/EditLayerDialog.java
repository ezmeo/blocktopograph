package com.mithrilmania.blocktopograph.flat;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.andreabaccega.formedittextvalidator.Validator;
import com.andreabaccega.widget.FormEditText;
import com.mithrilmania.blocktopograph.Log;
import com.mithrilmania.blocktopograph.R;
import com.mithrilmania.blocktopograph.minecraft.block.ListingBlock;
import com.mithrilmania.blocktopograph.databinding.DialogEditLayerBinding;
import com.mithrilmania.blocktopograph.util.UiUtil;

import java.io.Serializable;

import static com.mithrilmania.blocktopograph.flat.EditFlatFragment.EXTRA_KEY_LIST_EXISTING_SUM;
import static com.mithrilmania.blocktopograph.flat.EditFlatFragment.EXTRA_KEY_LIST_INDEX;
import static com.mithrilmania.blocktopograph.flat.EditFlatFragment.EXTRA_KEY_LIST_IS_ADD;
import static com.mithrilmania.blocktopograph.flat.EditFlatFragment.EXTRA_KEY_LIST_LAYER;
import static com.mithrilmania.blocktopograph.flat.EditFlatFragment.EXTRA_KEY_LIST_MAX_HEIGHT;

public final class EditLayerDialog extends AppCompatActivity {

    private boolean mIsAdd;
    private int mExistingSum;
    private int mMaxHeight;
    private int mPositon;
    private DialogEditLayerBinding mBinding;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBinding = DataBindingUtil.setContentView(this, R.layout.dialog_edit_layer);
        setResult(RESULT_CANCELED);

        Intent intent = getIntent();
        if (savedInstanceState != null || intent == null) {
            //The activity does not do anything worth restore.
            finish();
            return;
        }
        Serializable ser;
        Layer layer;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
            ser = intent.getSerializableExtra(EXTRA_KEY_LIST_LAYER);
            if (!(ser instanceof Layer)) {
                Log.d(this, "wtf?");
                finish();
                return;
            }
            layer = (Layer) ser;
        }
        else {
            layer = intent.getSerializableExtra(EXTRA_KEY_LIST_LAYER, Layer.class);
            if(layer == null) {
                Log.d(this, "wtf");
                finish();
                return;
            }
        }


        mPositon = intent.getIntExtra(EXTRA_KEY_LIST_INDEX, -1);
        mBinding.setLayer(layer);
        mIsAdd = intent.getBooleanExtra(EXTRA_KEY_LIST_IS_ADD, true);
        mExistingSum = intent.getIntExtra(EXTRA_KEY_LIST_EXISTING_SUM, 0);
        mMaxHeight = intent.getIntExtra(EXTRA_KEY_LIST_MAX_HEIGHT, 384);

        if (mIsAdd) setTitle(R.string.edit_flat_add_layer_title);
        else setTitle(R.string.edit_flat_edit_layer_title);

        FormEditText amountBar = mBinding.amount;
        amountBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                mBinding.amount.testValidity();
            }
        });
        amountBar.addValidator(new AmountValidator(getString(R.string.edit_layer_amount_constrait, mMaxHeight)));

        mBinding.icon.setImageBitmap(layer.block.getIcon(getAssets()));
        UiUtil.blendBlockColor(mBinding.frame, layer.block);
    }

    public void onClickChangeBlock(View view) {
//        startActivityForResult(
//                new Intent(this, PickBlockActivity.class), REQUEST_CODE_PICK_BLOCK
//        );
        launcher.launch(new Intent(this, PickBlockActivity.class));
    }

    public void onClickPositiveButton(View view) {
        Layer layer = mBinding.getLayer();
        String am = mBinding.amount.getText().toString();
        int ami = 1;
        if (!am.isEmpty()) try {
            ami = Integer.parseInt(am);
        } catch (NumberFormatException e) {
            //
        }
        layer.amount = ami;
        setResult(RESULT_OK, new Intent()
                .putExtra(EXTRA_KEY_LIST_INDEX, mPositon)
                .putExtra(EXTRA_KEY_LIST_IS_ADD, mIsAdd)
                .putExtra(EXTRA_KEY_LIST_LAYER, layer));
        finish();
    }
    ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            int resultCode = result.getResultCode();
            Intent data = result.getData();
            if (resultCode != RESULT_OK) return;
            assert data != null;
            ListingBlock block;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){block = (ListingBlock) data.getSerializableExtra(PickBlockActivity.EXTRA_KEY_BLOCK);}
            else {block = data.getSerializableExtra(PickBlockActivity.EXTRA_KEY_BLOCK, ListingBlock.class);}
            Layer layer = mBinding.getLayer();
            layer.block = block;
            mBinding.setLayer(layer);
            mBinding.icon.setImageBitmap(layer.block.getIcon(getAssets()));
            UiUtil.blendBlockColor(mBinding.frame, block);
            //mBinding.notifyChange();
        }
    });


    public class AmountValidator extends Validator {

        AmountValidator(String customErrorMessage) {
            super(customErrorMessage);
        }

        @Override
        public boolean isValid(EditText et) {
            String text = et.getText().toString();
            if (text.isEmpty()) return true;
            int val;
            try {
                val = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                return false;
            }
            return val >= 0 && val < mMaxHeight - mExistingSum;
        }
    }
}
