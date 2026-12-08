package com.mithrilmania.blocktopograph.nbt.tags;

import com.mithrilmania.blocktopograph.nbt.convert.NBTConstants;

import java.io.Serial;

public class IntTag extends Tag<Integer> {

    @Serial
    private static final long serialVersionUID = -4390371124151508132L;

    public IntTag(String name, int value) {
        super(name, value);
    }

    @Override
    public NBTConstants.NBTType getType() {
        return NBTConstants.NBTType.INT;
    }

    @Override
    public IntTag getDeepCopy() {
        return new IntTag(name, value);
    }
}