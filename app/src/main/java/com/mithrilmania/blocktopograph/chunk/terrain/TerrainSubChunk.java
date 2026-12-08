package com.mithrilmania.blocktopograph.chunk.terrain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mithrilmania.blocktopograph.WorldData;
import com.mithrilmania.blocktopograph.minecraft.block.Block;
import com.mithrilmania.blocktopograph.minecraft.block.BlockRegistry;
import com.mithrilmania.blocktopograph.minecraft.block.LegacyBlockRepr;
import com.mithrilmania.blocktopograph.minecraft.Dimension;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;

public abstract class TerrainSubChunk {

    private final WeakReference<BlockRegistry> mBlockRegistry;

    boolean mHasSkyLight;
    boolean mHasBlockLight;
    boolean mIsError;

    protected TerrainSubChunk(@NonNull BlockRegistry blockRegistry) {
        mBlockRegistry = new WeakReference<>(blockRegistry);
    }

    @Nullable
    public static TerrainSubChunk create(@NonNull byte[] rawData, @NonNull BlockRegistry blockRegistry) {
        TerrainSubChunk subChunk;
        ByteBuffer byteBuffer = ByteBuffer.wrap(rawData);
        subChunk = switch (rawData[0]) {
            case 0, 2, 3, 4, 5, 6, 7 -> new Pre_V1_2_13_TerrainSubChunk(byteBuffer, blockRegistry);
            case 1, 8, 9 -> new V1_2_13_TerrainSubChunk(byteBuffer, blockRegistry);
            default -> null;
        };
        return subChunk;
    }

    @Nullable
    public static TerrainSubChunk createEmpty(int preferredVersion, @NonNull BlockRegistry blockRegistry) {
        return switch (preferredVersion) {
            case 1, 8, 9 -> new V1_2_13_TerrainSubChunk(blockRegistry);
            default -> null;
        };
    }

    @NonNull
    protected Block getAir() {
        return wrapKnownBlock(LegacyBlockRepr.B_0_0_AIR);
    }

    @NonNull
    protected Block wrapKnownBlock(LegacyBlockRepr knownBlock) {
        // TODO: This would be not efficiency for old saves, add corresponding block to known blocks.
        return mBlockRegistry.get().createBlock(knownBlock);
    }

    @NonNull
    abstract public Block getBlock(int x, int y, int z, int layer);

    abstract public void setBlock(int x, int y, int z, int layer, @NonNull Block block);

    abstract public int getBlockLightValue(int x, int y, int z);

    abstract public int getSkyLightValue(int x, int y, int z);

    protected static int getOffset(int x, int y, int z) {
        return (((x << 4) | z) << 4) | y;
    }


    public final boolean hasBlockLight() {
        return mHasBlockLight;
    }


    public final boolean isError() {
        return mIsError;
    }

    @Nullable
    protected BlockRegistry getBlockRegistry() {
        BlockRegistry blockRegistry = mBlockRegistry.get();
        if (blockRegistry == null) {
            mIsError = true;
        }
        return blockRegistry;
    }

    abstract public void save(WorldData worldData, int chunkX, int chunkZ, Dimension dimension, int which) throws WorldData.WorldDBException, IOException;

}
