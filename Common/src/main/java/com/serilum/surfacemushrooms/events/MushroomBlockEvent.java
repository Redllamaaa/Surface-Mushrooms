package com.serilum.surfacemushrooms.events;

import com.serilum.collective.data.GlobalVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MushroomBlockEvent {
	public static boolean onMushroomPlace(Level world, Player player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec) {
		if (world.isClientSide()) {
			return true;
		}

		ItemStack itemstack = player.getItemInHand(hand);
		Item item = itemstack.getItem();
		Block block = Block.byItem(item);
		if ((!(block instanceof MushroomBlock))) {
			return true;
		}

		BlockState state = world.getBlockState(pos);
		if (!state.isSolidRender()) { // may place mushroom on block
			return true;
		}

		BlockPos above = pos.above();
		Block aboveblock = world.getBlockState(above).getBlock();
		if (aboveblock.equals(Blocks.AIR)) {
			BlockState placestate = block.defaultBlockState();
			world.setBlock(above, placestate, 3);

			player.swingAndResetAttackStrength(hand, SwingAnimation.DEFAULT, false);

			if (!player.isCreative()) {
				itemstack.shrink(1);
			}

			SoundEvents.GRASS.placeSound().ifPresent(sound -> world.playSound(player, player.getX(), player.getY(), player.getZ(), sound.value(), SoundSource.BLOCKS, 0.5F, 0.4F / (GlobalVariables.random.nextFloat() * 0.4F + 0.8F)));
			return false;
		}
		return true;
	}
}