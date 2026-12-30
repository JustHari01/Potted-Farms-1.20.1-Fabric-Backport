package dev.justhari.farms;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.block.*;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.enchantment.*;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.*;
import net.minecraft.loot.context.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;

public final class Farms implements ModInitializer {
    private final Map<ServerWorld,Set<ItemFrameEntity>> frames=new IdentityHashMap<>();
    private static final Map<Item,Integer> PERIOD=Map.of(
        Items.GOLDEN_AXE,100, Items.NETHERITE_AXE,200, Items.DIAMOND_AXE,300,
        Items.IRON_AXE,400, Items.STONE_AXE,500, Items.WOODEN_AXE,600);
    private static final Map<Block,String> POTS=Map.ofEntries(
        Map.entry(Blocks.POTTED_ACACIA_SAPLING,"acacia"),
        Map.entry(Blocks.POTTED_AZALEA_BUSH,"azalea"),
        Map.entry(Blocks.POTTED_BAMBOO,"bamboo"),
        Map.entry(Blocks.POTTED_BIRCH_SAPLING,"birch"),
        Map.entry(Blocks.POTTED_BROWN_MUSHROOM,"brown_mushroom"),
        Map.entry(Blocks.POTTED_CACTUS,"cactus"),
        Map.entry(Blocks.POTTED_CHERRY_SAPLING,"cherry"),
        Map.entry(Blocks.POTTED_CRIMSON_FUNGUS,"crimson_fungus"),
        Map.entry(Blocks.POTTED_DARK_OAK_SAPLING,"dark_oak"),
        Map.entry(Blocks.POTTED_DEAD_BUSH,"dead_bush"),
        Map.entry(Blocks.POTTED_FLOWERING_AZALEA_BUSH,"flowering_azalea"),
        Map.entry(Blocks.POTTED_JUNGLE_SAPLING,"jungle"),
        Map.entry(Blocks.POTTED_MANGROVE_PROPAGULE,"mangrove"),
        Map.entry(Blocks.POTTED_OAK_SAPLING,"oak"),
        Map.entry(Blocks.POTTED_RED_MUSHROOM,"red_mushroom"),
        Map.entry(Blocks.POTTED_SPRUCE_SAPLING,"spruce"),
        Map.entry(Blocks.POTTED_WARPED_FUNGUS,"warped"));
    private static final Set<String> FREE=Set.of("bamboo","cactus","dead_bush");

    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((e,w)->{
            if(e instanceof ItemFrameEntity frame)
                frames.computeIfAbsent(w,k->new HashSet<>()).add(frame);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,w)->{
            if(e instanceof ItemFrameEntity frame && frames.containsKey(w)) frames.get(w).remove(frame);
        });
        ServerWorldEvents.UNLOAD.register((server,w)->frames.remove(w));
        ServerTickEvents.END_WORLD_TICK.register(w->{
            if(w.getTime()%100!=0) return;
            for(var frame:List.copyOf(frames.getOrDefault(w,Set.of()))) {
                if(frame.isRemoved() || frame.getHorizontalFacing()!=Direction.UP) continue;
                var axe=frame.getHeldItemStack();
                var period=PERIOD.get(axe.getItem());
                if(period!=null && w.getTime()%period==0) harvest(w,frame,axe.copy());
            }
        });
    }

    private static boolean retire(ItemFrameEntity frame,ItemStack axe,HopperBlockEntity hopper) {
        if(axe.getDamage()<axe.getMaxDamage()-1) return false;
        for(int i=0;i<hopper.size();i++) if(hopper.getStack(i).isEmpty()) {
            frame.setHeldItemStack(ItemStack.EMPTY,false);
            hopper.setStack(i,axe.copy());
            hopper.markDirty();
            break;
        }
        return true;
    }

    private static void harvest(ServerWorld w,ItemFrameEntity frame,ItemStack axe) {
        BlockPos center=frame.getBlockPos().down();
        if(!(w.getBlockEntity(center) instanceof HopperBlockEntity hopper)) return;
        boolean silk=EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH,axe)>0;
        for(Direction dir:Direction.Type.HORIZONTAL) {
            BlockPos side=center.offset(dir);
            if(!w.isChunkLoaded(side)) continue;
            var state=w.getBlockState(side);
            if(!state.isOf(Blocks.HOPPER) || state.get(HopperBlock.FACING)!=dir.getOpposite()) continue;
            String plant=POTS.get(w.getBlockState(side.up()).getBlock());
            if(plant==null) continue;
            if(retire(frame,axe,hopper)) return;
            var table=w.getServer().getLootManager().getLootTable(new Identifier("potted_farms",plant+(silk?"_silk":"")));
            var context=new LootContextParameterSet.Builder(w)
                .add(LootContextParameters.ORIGIN,frame.getPos()).build(LootContextTypes.CHEST);
            var drops=table.generateLoot(context);
            if(drops.isEmpty()) continue;
            boolean inserted=false;
            for(ItemStack drop:drops) {
                int count=drop.getCount();
                var rest=HopperBlockEntity.transfer(null,hopper,drop,null);
                if(rest.getCount()<count) inserted=true;
            }
            if(!inserted) continue;
            w.playSound(null,center,SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM,SoundCategory.BLOCKS,0.3f,1f);
            if(!FREE.contains(plant) && EnchantmentHelper.getLevel(Enchantments.MENDING,axe)==0) {
                axe.damage(1,w.random,null);
                frame.setHeldItemStack(axe.copy(),false);
                if(retire(frame,axe,hopper)) return;
            }
        }
    }
}
