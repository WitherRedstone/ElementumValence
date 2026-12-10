package com.chinaex123.elementum_valence.compat.jade;

import com.chinaex123.elementum_valence.ElementumValence;
import com.chinaex123.elementum_valence.common.block.FertilizedFarmlandBlock;
import com.chinaex123.elementum_valence.common.block.VariantFarmlandBlock;
import com.chinaex123.elementum_valence.compat.jade.block.FarmlandDegradeComponentProvider;
import com.chinaex123.elementum_valence.compat.jade.block.FarmlandDegradeDataProvider;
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
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(FarmlandDegradeComponentProvider.INSTANCE, VariantFarmlandBlock.class);
        registration.registerBlockComponent(FarmlandDegradeComponentProvider.INSTANCE, FertilizedFarmlandBlock.class);
    }
}
