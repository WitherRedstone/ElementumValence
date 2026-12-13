package com.chinaex123.elementum_valence.client.machine.tank;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidTankRenderState extends BlockEntityRenderState {
    public FluidStack fluid = FluidStack.EMPTY;
    public int capacity;
    public AABB box = new AABB(0.128, 0.128, 0.128, 0.872, 0.809, 0.872);
}
