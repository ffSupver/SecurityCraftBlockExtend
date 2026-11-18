package com.ffsupver.securityCraftBlockExtend.util;

import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class OwnerUtil {
    public static boolean canInteract(Level level, BlockPos pos, Player player){
        Owner owner = null;
        if (level.getBlockEntity(pos) instanceof IOwnable iOwnable){
            owner = iOwnable.getOwner();
        }
        return owner != null && owner.isTreatedTheSameAs(new Owner(player));
    }
}
