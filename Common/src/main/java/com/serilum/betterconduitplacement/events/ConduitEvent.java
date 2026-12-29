package com.serilum.betterconduitplacement.events;

import com.serilum.betterconduitplacement.config.ConfigHandler;
import com.serilum.betterconduitplacement.util.Util;
import com.natamus.collective.functions.BlockFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class ConduitEvent {
	public static InteractionResult onWaterClick(Player player, Level level, InteractionHand hand) {
		ItemStack handStack = player.getItemInHand(hand);
		if (level.isClientSide()) {
			return InteractionResult.PASS;
		}

		if (!handStack.getItem().equals(Items.CONDUIT)) {
			return InteractionResult.PASS;
		}

		Vec3 look = player.getLookAngle();
		float distance = 2.0F;
		double dx = player.getX() + (look.x * distance);
		double dy = player.getY() + (look.y * distance) + 2;
		double dz = player.getZ() + (look.z * distance);

		BlockPos frontPos = BlockPos.containing(dx, dy, dz);

		if (!level.getBlockState(frontPos).getBlock().equals(Blocks.WATER)) {
			return InteractionResult.PASS;
		}

		level.setBlockAndUpdate(frontPos, Blocks.CONDUIT.defaultBlockState());

		if (!player.isCreative()) {
			handStack.shrink(1);
		}

		return InteractionResult.SUCCESS;
	}

	public static boolean onConduitClick(Level level, Player player, InteractionHand hand, BlockPos conduitPos, BlockHitResult hitResult) {
		if (level.isClientSide()) {
			return true;
		}

		if (!level.getBlockState(conduitPos).getBlock().equals(Blocks.CONDUIT)) {
			return true;
		}

		ItemStack handStack = player.getItemInHand(hand);
		if (!BlockFunctions.isOneOfBlocks(Util.conduitBlocks, handStack)) {
			return true;
		}

		ServerLevel serverLevel = (ServerLevel)level;
		boolean set = false;

		while (handStack.getCount() > 0) {
			BlockPos nextPos = Util.getNextLocation(level, conduitPos);
			if (nextPos == null) {
				if (Util.fillInsideWithWater(serverLevel, conduitPos, player)) {
					set = true;
				}
				break;
			}

			Util.dropReplacedBlock(serverLevel, conduitPos, nextPos, player);
			level.setBlockAndUpdate(nextPos, Block.byItem(handStack.getItem()).defaultBlockState());

			if (!player.isCreative()) {
				handStack.shrink(1);
			}

			set = true;
			if (!player.isShiftKeyDown()) {
				break;
			}
		}

		return !set;
	}

	public static void onBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (level.isClientSide()) {
			return;
		}

		if (!ConfigHandler.breakConduitBlocks) {
			return;
		}

		if (!state.getBlock().equals(Blocks.CONDUIT)) {
			return;
		}

		Util.destroyAllConduitBlocks(level, pos);
	}
}
