package com.mithrilmania.blocktopograph.minecraft.block;

import java.io.Serializable;

public class BlockType implements Serializable {

    private final String name;

    public BlockType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
