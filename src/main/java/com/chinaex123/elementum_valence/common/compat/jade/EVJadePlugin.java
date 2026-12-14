package com.chinaex123.elementum_valence.common.compat.jade;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.FertilizedFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.common.compat.jade.block.FarmlandDegradeComponentProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.GasPipeComponentProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.GasPipeDataProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.GasTankComponentProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.GasTankDataProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.FluidTankComponentProvider;
import com.chinaex123.elementum_valence.common.compat.jade.block.FluidTankDataProvider;
import com.chinaex123.elementum_valence.common.block.machine.GasTankBlock;
import com.chinaex123.elementum_valence.common.block.machine.FluidTankBlock;
import com.chinaex123.elementum_valence.common.block.pipe.GasPipeBlock;
import com.chinaex123.elementum_valence.common.compat.jade.block.FarmlandDegradeDataProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(ElementumValence.MODID)
public class EVJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(FarmlandDegradeDataProvider.INSTANCE, VariantFarmlandBlock.class);
        registration.registerBlockDataProvider(FarmlandDegradeDataProvider.INSTANCE, FertilizedFarmlandBlock.class);
        registration.registerBlockDataProvider(GasPipeDataProvider.INSTANCE, GasPipeBlock.class);
        registration.registerBlockDataProvider(GasTankDataProvider.INSTANCE, GasTankBlock.class);
        registration.registerBlockDataProvider(FluidTankDataProvider.INSTANCE, FluidTankBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(FarmlandDegradeComponentProvider.INSTANCE, VariantFarmlandBlock.class);
        registration.registerBlockComponent(FarmlandDegradeComponentProvider.INSTANCE, FertilizedFarmlandBlock.class);
        registration.registerBlockComponent(GasPipeComponentProvider.INSTANCE, GasPipeBlock.class);
        registration.registerBlockComponent(GasTankComponentProvider.INSTANCE, GasTankBlock.class);
        registration.registerBlockComponent(FluidTankComponentProvider.INSTANCE, FluidTankBlock.class);
    }
}
