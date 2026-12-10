package com.mithrilmania.blocktopograph.minecraft.block;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mithrilmania.blocktopograph.nbt.tags.CompoundTag;
import com.mithrilmania.blocktopograph.nbt.tags.Tag;

import java.io.Serializable;
import java.util.ArrayList;

public class Block implements Serializable {

    @NonNull
    private final BlockType blockType;

    @NonNull
    private final LegacyBlockRepr legacyBlock;

    private final ListingBlock listingBlock;

    @NonNull
    private final CompoundTag states;

    private final boolean useLegacyColor;

    private final int version;

    Block(@NonNull BlockType blockType, @NonNull CompoundTag states, int version) {
        this.blockType = blockType;
        this.states = states;
        this.version = version;
        LegacyBlockRepr legacyBlock = BlockWithStatesToLegacyBlockMapper.getBestRepr(this);
        if (legacyBlock == null) {
            for (ListingBlock lb : ListingBlock.values()) {
                if (lb.getIdentifier().equals(blockType.name())) {
                    break;
                }
            }
            legacyBlock = LegacyBlockRepr.guessBlockNew(blockType.name());
        }
        this.legacyBlock = legacyBlock;
        this.listingBlock = ListingBlock.getBlock(blockType.name());
        this.useLegacyColor = (listingBlock != null && listingBlock.getLegacy_id() >= 0);
    }

    Block(@NonNull BlockType blockType, @NonNull LegacyBlockRepr legacyBlock, int version) {
        this.blockType = blockType;
        this.states = new CompoundTag("states", new ArrayList<>());
        this.useLegacyColor = true;
        this.version = version;
        this.legacyBlock = legacyBlock;
        this.listingBlock = ListingBlock.getBlock(blockType.name());
    }

    @NonNull
    public String getBlockType() {
        return blockType.name();
    }

    public int getVersion() {
        return version;
    }

    public boolean isOfSameType(Block block) {
        return blockType == block.blockType;
    }

    public Tag getState(String key) {
        return states.getChildTagByKey(key);
    }

    @NonNull
    public LegacyBlockRepr getLegacyBlock() {
        return legacyBlock;
    }

    @NonNull
    public ListingBlock getListingBlock() {
        return listingBlock;
    }

    public int getColor() {
        if (useLegacyColor) return legacyBlock.color;
        else return listingBlock.getColor();
    }

    @NonNull
    public CompoundTag getStates() {
        return states;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (!(obj instanceof Block another)) return false;
        // Ref compare.
        if (blockType != another.blockType) return false;
        return states.equals(another.states);
    }

}
