package com.smd.gctcore.common.mixin;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;
import zone.rong.mixinbooter.IEarlyMixinLoader;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

@SortingIndex(9999)
// must be > 1000 so we're after the srg transformer
public class MixinCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    @Override
    public String[] getASMTransformerClass() {
        return null;
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Nullable
    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        // QIO Processing is a separate Forge mod, even in Mekanism's All JAR.
        StringJoiner states = new StringJoiner(";");
        for (String entry : System.getProperty("fml.modStates", "").split("[;:]")) {
            String state = entry.trim();
            if (!state.isEmpty() && !state.startsWith("mekanismqioprocessing=")) {
                states.add(state);
            }
        }
        System.setProperty("fml.modStates", states.add("mekanismqioprocessing=false").toString());
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }

    @Override
    public List<String> getMixinConfigs() {
        return Arrays.asList(
                "mixins.gctcore.vanilla.json",
                "mixins.gctcore.stygian.json"
        );
    }
}
