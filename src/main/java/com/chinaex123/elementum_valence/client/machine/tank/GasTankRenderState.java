package com.chinaex123.elementum_valence.client.machine.tank;

import com.chinaex123.elementum_core.api.gas.GasStack;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.AABB;

public class GasTankRenderState extends BlockEntityRenderState {
    public GasStack gas = GasStack.EMPTY;
    public int capacity;
    public AABB box = new AABB(0.1875, 0.0625, 0.1875, 0.8125, 0.7995, 0.8125);
}
