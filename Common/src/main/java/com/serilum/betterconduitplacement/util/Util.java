package com.serilum.betterconduitplacement.util;

import com.serilum.betterconduitplacement.config.ConfigHandler;
import com.serilum.collective.functions.BlockFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Util {
	public final static List<Block> conduitBlocks = new ArrayList<>(Arrays.asList(Blocks.PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN));

	public static BlockPos getNextLocation(Level level, BlockPos conduitPos) {
		for (int n = 0; n < 42; n++) {
			BlockPos framePos = getNextConduitPosition(conduitPos, n);
			Block frameBlock = level.getBlockState(framePos).getBlock();
			if (!BlockFunctions.isOneOfBlocks(conduitBlocks, frameBlock)) {
				if (frameBlock.equals(Blocks.BEDROCK)) {
					return null;
				}
				return framePos.immutable();
			}
		}

		return null;
	}

	private static boolean isFrameComplete(Level level, BlockPos conduitPos) {
		for (int n = 0; n < 42; n++) {
			Block frameBlock = level.getBlockState(getNextConduitPosition(conduitPos, n)).getBlock();
			if (!BlockFunctions.isOneOfBlocks(conduitBlocks, frameBlock)) {
				return false;
			}
		}

		return true;
	}

	public static boolean fillInsideWithWater(ServerLevel level, BlockPos conduitPos, Player player) {
		if (!isFrameComplete(level, conduitPos)) {
			return false;
		}

		boolean filled = false;

		for (BlockPos insidePos : BlockPos.betweenClosed(conduitPos.offset(-1, -1, -1), conduitPos.offset(1, 1, 1))) {
			Block insideBlock = level.getBlockState(insidePos).getBlock();
			if (insideBlock.equals(Blocks.WATER) || insideBlock.equals(Blocks.CONDUIT) || insideBlock.equals(Blocks.BEDROCK)) {
				continue;
			}

			if (!BlockFunctions.isOneOfBlocks(conduitBlocks, insideBlock)) {
				dropReplacedBlock(level, conduitPos, insidePos, player);
				level.setBlockAndUpdate(insidePos, Blocks.WATER.defaultBlockState());
				filled = true;
			}
		}

		return filled;
	}

	public static void dropReplacedBlock(ServerLevel level, BlockPos conduitPos, BlockPos replacedPos, Player player) {
		if (!ConfigHandler.dropReplacedBlockTopConduit) {
			return;
		}

		ItemStack replacedStack = getReplacedBlockItem(level, replacedPos, player);
		if (!replacedStack.isEmpty()) {
			level.addFreshEntity(new ItemEntity(level, conduitPos.getX(), conduitPos.getY()+1, conduitPos.getZ(), replacedStack));
		}
	}

	private static ItemStack getReplacedBlockItem(ServerLevel level, BlockPos pos, Player player) {
		BlockState blockState = level.getBlockState(pos);
		Block block = blockState.getBlock();

		for (ItemStack dropStack : Block.getDrops(blockState, level, pos, level.getBlockEntity(pos), player, ItemStack.EMPTY)) {
			if (dropStack.is(block.asItem())) {
				return dropStack;
			}
		}

		if (dropsWithOtherHalf(blockState)) {
			return ItemStack.EMPTY;
		}

		return new ItemStack(block, 1);
	}

	private static boolean dropsWithOtherHalf(BlockState blockState) {
		if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			return blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF).equals(DoubleBlockHalf.UPPER);
		}

		return blockState.hasProperty(BlockStateProperties.BED_PART) && blockState.getValue(BlockStateProperties.BED_PART).equals(BedPart.FOOT);
	}

	public static void destroyAllConduitBlocks(Level level, BlockPos conduitPos) {
		for (int n = 0; n < 42; n++) {
			BlockPos framePos = getNextConduitPosition(conduitPos, n);
			Block frameBlock = level.getBlockState(framePos).getBlock();
			if (BlockFunctions.isOneOfBlocks(conduitBlocks, frameBlock)) {
				level.setBlockAndUpdate(framePos, Blocks.WATER.defaultBlockState());
				level.addFreshEntity(new ItemEntity(level, conduitPos.getX(), conduitPos.getY()+1, conduitPos.getZ(), new ItemStack(frameBlock, 1)));
			}
		}
	}

	private static BlockPos getNextConduitPosition(BlockPos conduitpos, int count) {
		return switch (count) {
			case 0 -> conduitpos.above(2).east(2);
			case 1 -> conduitpos.above(2).east(1);
			case 2 -> conduitpos.above(2);
			case 3 -> conduitpos.above(2).west(1);
			case 4 -> conduitpos.above(2).west(2);
			case 5 -> conduitpos.above(1).west(2);
			case 6 -> conduitpos.west(2);
			case 7 -> conduitpos.below(1).west(2);
			case 8 -> conduitpos.below(2).west(2);
			case 9 -> conduitpos.below(2).west(1);
			case 10 -> conduitpos.below(2);
			case 11 -> conduitpos.below(2).east(1);
			case 12 -> conduitpos.below(2).east(2);
			case 13 -> conduitpos.below(1).east(2);
			case 14 -> conduitpos.east(2);
			case 15 -> conduitpos.above(1).east(2);
			case 16 -> conduitpos.above(2).north(1);
			case 17 -> conduitpos.above(2).north(2);
			case 18 -> conduitpos.above(1).north(2);
			case 19 -> conduitpos.north(2);
			case 20 -> conduitpos.below(1).north(2);
			case 21 -> conduitpos.below(2).north(2);
			case 22 -> conduitpos.below(2).north(1);
			case 23 -> conduitpos.below(2).south(1);
			case 24 -> conduitpos.below(2).south(2);
			case 25 -> conduitpos.below(1).south(2);
			case 26 -> conduitpos.south(2);
			case 27 -> conduitpos.above(1).south(2);
			case 28 -> conduitpos.above(2).south(2);
			case 29 -> conduitpos.above(2).south(1);
			case 30 -> conduitpos.south(2).east(1);
			case 31 -> conduitpos.south(2).east(2);
			case 32 -> conduitpos.south(1).east(2);
			case 33 -> conduitpos.north(1).east(2);
			case 34 -> conduitpos.north(2).east(2);
			case 35 -> conduitpos.north(2).east(1);
			case 36 -> conduitpos.north(2).west(1);
			case 37 -> conduitpos.north(2).west(2);
			case 38 -> conduitpos.north(1).west(2);
			case 39 -> conduitpos.south(1).west(2);
			case 40 -> conduitpos.south(2).west(2);
			case 41 -> conduitpos.south(2).west(1);
			default -> null;
		};
	}
}
