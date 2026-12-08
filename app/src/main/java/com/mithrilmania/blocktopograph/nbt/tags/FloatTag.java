package com.mithrilmania.blocktopograph.nbt.tags;

import com.mithrilmania.blocktopograph.nbt.convert.NBTConstants;

import java.io.Serial;

public class FloatTag extends Tag<Float> {

    @Serial
    private static final long serialVersionUID = -1566271877968979568L;

    public FloatTag(String name, float value) {
        super(name, value);
    }

    @Override
    public NBTConstants.NBTType getType() {
        return NBTConstants.NBTType.FLOAT;
    }

    @Override
    public FloatTag getDeepCopy() {
        return new FloatTag(name, value);
    }
}