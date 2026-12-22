package com.smd.gctcore.common.config;

import com.cleanroommc.configanytime.ConfigAnytime;
import com.smd.gctcore.Tags;
import net.minecraftforge.common.config.Config;

@Config(modid = Tags.MOD_ID, name = "GCTCore/GCTCore")
public class GCTCoreConfig {

    @Config.Comment("调整水体与熔岩的视觉清晰度")
    @Config.Name("清澈的水")
    public static CleanWater cleanwater = new CleanWater();

    @Config.Comment("在玩家背包中滚动超出屏幕高度的物品提示框，创造模式下仅限玩家背包页")
    @Config.Name("物品提示框滚动")
    public static TooltipScroll tooltipScroll = new TooltipScroll();

    public static class TooltipScroll {

        @Config.Comment("是否自动滚动过长的物品提示框。显示 1 秒后开始滚动，到底后停留 1 秒，再回到顶部循环")
        @Config.Name("启用提示框滚动")
        public boolean enabled = true;

        @Config.RangeDouble(min = Double.MIN_VALUE)
        @Config.Comment("仅支持正数，数值越大滚动越快。默认为 1.0，每秒约滚动 3 行，无效值按默认速度处理")
        @Config.Name("自动滚动灵敏度")
        public double sensitivity = 1.0D;
    }

    public static class CleanWater {

        @Config.Comment("是否启用水下雾效调整")
        public boolean enableWater = true;

        @Config.RangeDouble(min = 0, max = 5)
        @Config.Comment("水下雾密度（0-5），原版为 0.1")
        public double fogDensityWater = 0.0f;

        @Config.Comment("是否启用熔岩下雾效调整")
        public boolean enableLava = true;

        @Config.RangeDouble(min = 0, max = 5)
        @Config.Comment("熔岩下雾密度（0-5），原版为 2.0")
        public double fogDensityLava = 0.0f;
    }

    static {
        ConfigAnytime.register(GCTCoreConfig.class);
    }
}
