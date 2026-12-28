package com.smd.gctcore.common.config;

import com.cleanroommc.configanytime.ConfigAnytime;
import com.smd.gctcore.Tags;
import net.minecraftforge.common.config.Config;

@Config(modid = Tags.MOD_ID, name = "GCTCore/GCTMixin")
public class GCTMixinConfig {

    @Config.Comment({"是否缓存 AmbientSounds 的群系名称、正则与匹配结果，避免声音条件检查时重复编译正则",
            "同时缓存不匹配的结果，声音引擎重新初始化时自动清空"})
    @Config.Name("Enable AmbientSounds Biome Cache")
    @Config.RequiresMcRestart
    public static boolean enableAmbientSoundsBiomeCache = true;

    @Config.Comment({"是否使用局部名称索引加速 GeckoLib 骨架建树"})
    @Config.Name("Enable GeckoLib Hierarchy Index")
    @Config.RequiresMcRestart
    public static boolean enableGeckoHierarchyIndex = true;

    @Config.Comment({"是否避免 NuclearCraft 附加包对已有 ContentTweaker 资源的重复备份和覆盖"})
    @Config.Name("Enable NuclearCraft Resource Merge")
    @Config.RequiresMcRestart
    public static boolean enableNuclearCraftResourceMerge = true;

    @Config.Comment({"是否跳过 NuclearCraft 在 postInit 阶段自动导出 config/nuclearcraft.ncpf.json",
            "该文件仅供外部反应堆规划器使用，游戏运行时不会读取；跳过可减少约 1 秒启动耗时",
            "需要重新生成时可临时关闭本项，或添加 JVM 参数 -Dgctcore.exportNcpf=true"})
    @Config.Name("Disable NuclearCraft NCPF Auto Export")
    @Config.RequiresMcRestart
    public static boolean disableNuclearCraftNCPFExport = true;

    @Config.Comment({"是否优化 CustomLoadingScreen 在 construct 阶段的资源重载",
            "1) 跳过 MinecraftDisplayerRenderer 构造函数中重复触发的第二次全量 refreshResources()",
            "2) 在 ClsManager.load() 首次刷新资源包时跳过耗时的全模组 LanguageManager 语言文件重载（留待后续 FML 初始化统一加载）"})
    @Config.Name("Enable CustomLoadingScreen Resource Reload Optimization")
    @Config.RequiresMcRestart
    public static boolean enableCustomLoadingScreenResourceReloadOptimization = true;

    @Config.Comment({"是否缓存 JAOPCA 的资源存在性检查结果，避免流体渲染时反复查询纹理文件",
            "同时缓存不存在的资源，资源包重载开始时自动清空"})
    @Config.Name("Enable JAOPCA Resource Cache")
    @Config.RequiresMcRestart
    public static boolean enableJAOPCAResourceCache = true;

    @Config.Comment({"是否避免 InGame Info XML 图标缓存命中时深拷贝物品 NBT",
            "仅在新缓存键写入时保存独立 NBT 快照，保留数量、耐久和图标叠层状态区分"})
    @Config.Name("Enable IGI Item Cache Optimization")
    @Config.RequiresMcRestart
    public static boolean enableIGIItemCacheOptimization = true;

    @Config.Comment({"是否修复 InGame Info XML CanoeEdition 3.0.0.20 的 HUD 行重复入队",
            "每行只保留一次，避免文字和物品图标重复绘制"})
    @Config.Name("Enable IGI Duplicate Overlay Fix")
    @Config.RequiresMcRestart
    public static boolean enableIGIDuplicateOverlayFix = true;

    @Config.Comment({"是否启用 JEI 启动时 ExtraTrees 与 TComp 的优化"})
    @Config.Name("Enable JEI Startup Optimizations")
    @Config.RequiresMcRestart
    public static boolean enableJEIStartupOptimizations = true;

    @Config.Comment({"是否跳过 HEI IngredientFilter.collapsedSize() 的全列表遍历计数，直接返回 size()",
            "适用于关闭折叠分组时，消除 HEI 4.38+ 每帧绘制翻页按钮的无效遍历开销"})
    @Config.Name("Enable HEI Collapsed Size Fast Path")
    public static boolean enableHEICollapsedSizeCache = true;

    @Config.Comment({"是否在 HEI 开启 startInBackground 时取消对单人世界列表与多人服务器列表的阻断",
            "允许直接打开世界/服务器列表并选择进入；若进图或连服时 HEI 仍未加载完成，则停留在原版加载世界/连接服务器界面等待其结束"})
    @Config.Name("Enable HEI Background World List Unlock")
    @Config.RequiresMcRestart
    public static boolean enableHEIBackgroundWorldListUnlock = true;

    @Config.Comment({"是否优化单人进存档阶段的垃圾回收时机",
            "1) 跳过原版 launchIntegratedServer 开头会阻塞主线程约 1.5 秒的 System.gc() 调用",
            "2) 替换为在每次启动首次进入单人存档、内置服务端准备完毕即将连入时触发一次真正的 STW Full GC"})
    @Config.Name("Enable World Load Full GC Optimization")
    @Config.RequiresMcRestart
    public static boolean enableWorldLoadFullGcOptimization = true;

    @Config.Comment({"是否禁用匠魂进化法杖右键的投射物属性"})
    @Config.Name("Enable Mixin")
    @Config.RequiresMcRestart
    public static boolean enableMixinItemToolSceptre = true;

    @Config.Comment({"是否禁用伤害粒子"})
    @Config.Name("Enable Damage Particle Mixin")
    @Config.RequiresMcRestart
    public static boolean enableDamageParticleMixin = true;

    @Config.Comment({"是否启用凋零战利品表"})
    @Config.Name("Enable Wither Loot Mixin")
    @Config.RequiresMcRestart
    public static boolean enableWitherLootMixin = true;

    @Config.Comment({"是否启用区块渲染优化"})
    @Config.Name("Enable Chunk Queue Resizing Mixin")
    @Config.RequiresMcRestart
    public static boolean enableChunkQueueResizingMixin = true;

    @Config.Comment({"是否限制区块渲染器 (ChunkRenderDispatcher) 缓冲池数量上限",
            "可避免 LoliASM 10 倍池化与 Lumenized Bloom 渲染层叠加导致堆外原生内存暴涨"})
    @Config.Name("Enable Chunk Render Builder Cap")
    @Config.RequiresMcRestart
    public static boolean enableChunkRenderBuilderCap = true;

    @Config.Comment({"区块渲染器 (ChunkRenderDispatcher) 缓冲池数量上限",
            "仅在启用限制且原始池大小超过该值时生效；默认 20 可兼顾高视距缓冲余量与堆外内存节省"})
    @Config.Name("Max Chunk Render Builders")
    @Config.RangeInt(min = 1, max = 256)
    @Config.RequiresMcRestart
    public static int maxChunkRenderBuilders = 20;

    @Config.Comment({"是否优化 AE2 普通及无线合成终端的连续合成，包含多态合成兼容"})
    @Config.Name("Enable AE2 Crafting Recipe Cache")
    @Config.RequiresMcRestart
    public static boolean enableAE2CraftingRecipeCache = true;

    @Config.Comment({"是否优化 RandomComplement 的 AE2 终端置顶排序",
            "每轮只读取一次优先物品集合，集合为空时跳过置顶排序，保留原有排序与置顶规则"})
    @Config.Name("Enable RandomComplement Terminal Sort Optimization")
    @Config.RequiresMcRestart
    public static boolean enableRandomComplementTerminalSortOptimization = true;

    @Config.Comment({"是否禁止 HammerLib 启动时联网拉取链接仓库、每日标语与 StopModReposts 列表",
            "关闭后不再请求 pastebin/gist/zeith.org/stopmodreposts.org，避免主线程卡顿及无网络或类加载异常导致启动崩溃"})
    @Config.Name("Disable HammerLib Link Repository Fetch")
    @Config.RequiresMcRestart
    public static boolean disableHammerLibLinkRepository = true;

    @Config.Comment({"是否在 CompactMachines3 postInit 完成后释放 AnnotatedInstanceUtil.asmData",
            "CompactMachines3 仅在初始化阶段读取该 ASM 扫描表，清理后可释放约百 MiB 堆内存"})
    @Config.Name("Enable CompactMachines3 ASMData Cleanup")
    @Config.RequiresMcRestart
    public static boolean enableCompactMachinesASMDataCleanup = true;

    @Config.Comment({"是否将星辉魔法 (AstralSorcery) 技能树界面渲染缓冲改为按需懒加载并在关闭界面时释放",
            "避免游戏启动后永久占用约 64 MiB 堆外直接内存"})
    @Config.Name("Enable AstralSorcery PerkTree Lazy Buffers")
    @Config.RequiresMcRestart
    public static boolean enableAstralPerkTreeLazyBuffers = true;

    @Config.Comment({"是否将 BetterNether 下界城市结构管理器 (BNWorldGenerator.cityManager) 改为按需懒加载与软引用缓存",
            "未进入下界时不构建，离开下界或世界卸载时保存并释放内存"})
    @Config.Name("Enable BetterNether City Lazy Cache")
    @Config.RequiresMcRestart
    public static boolean enableBetterNetherCityLazyCache = true;

    @Config.Comment({"是否将原版 StatList / StatCrafting 的物品名称与 HoverEvent 悬浮文本改为按需懒构造",
            "避免初始化阶段为全物品统计项预生成 NBTTagCompound、Style 与 TextComponent 树而长期占用约 70–85 MiB 堆内存"})
    @Config.Name("Enable Lazy Stat Names")
    @Config.RequiresMcRestart
    public static boolean enableLazyStatNames = true;

    @Config.Comment({"是否在 PreInit 阶段合并多次 Minecraft / FML 资源包重载请求，并在 PreInit 结束后统一执行一次",
            "可避免 Additions、Quark、AquaAcrobatics 等模组触发多次全量或部分资源重刷与 Patchouli 重复解析"})
    @Config.Name("Enable PreInit Resource Reload Coalescing")
    @Config.RequiresMcRestart
    public static boolean enablePreInitResourceReloadCoalescing = true;

    @Config.Comment({"是否将 Kirino ECS 的 ClassGraph 注解扫描限定到实际包含目标包的类路径来源（仅 Cleanroom）",
            "避免 CleanECSRuntime 初始化阶段用 68 个工作线程枚举并读取全部模组 JAR"})
    @Config.Name("Enable Kirino ECS Scan Optimization")
    @Config.RequiresMcRestart
    public static boolean enableKirinoECSScanOptimization = true;

    @Config.Comment({"是否修复失落城市 (Lost Cities) 在 REID/JEID 环境下因 16 位 char 方块状态 ID 截断导致的建筑方块错乱或消失"})
    @Config.Name("Enable LostCities REID BlockState Fix")
    @Config.RequiresMcRestart
    public static boolean enableLostCitiesREIDFix = true;

    @Config.Comment({"是否缓存 NetherEx PigtificateVillageManager 中不存在村庄数据的维度",
            "避免主世界、末地等无村庄数据的维度在每个服务端 tick 都反复执行磁盘 File.exists() 检查"})
    @Config.Name("Enable NetherEx Village Data Negative Cache")
    @Config.RequiresMcRestart
    public static boolean enableNetherExVillageDataNegativeCache = true;

    @Config.Comment({"是否在原版 WorldEntitySpawner.canCreatureTypeSpawnAtLocation 入口检查目标方块所在区块是否已加载",
            "避免刷怪偏移跨出已加载视距边界时触发同步磁盘区块加载 (ChunkIOExecutor.syncChunkLoad)"})
    @Config.Name("Enable WorldEntitySpawner Loaded Chunk Check")
    @Config.RequiresMcRestart
    public static boolean enableWorldEntitySpawnerLoadedChunkCheck = true;

    @Config.Comment({"是否修复 ZenRecipeReloading 的血魔法（地狱火锻炉、炼金桌、血之祭坛）配方回滚",
            "改为按本次新增的配方实例直接移除，避免 /ct reload 先清空 CrT 矿辞后再回滚时触发 OreDictionary.getOres(...).get(0) 越界或删除失败"})
    @Config.Name("Enable ZenRecipeReloading BloodMagic Undo Fix")
    @Config.RequiresMcRestart
    public static boolean enableZenRecipeReloadingBloodMagicFix = true;

    @Config.Comment({"是否修复 ClientCommandHandler.autoComplete 在原位修改补全列表导致的崩溃",
            "先将 getTabCompletions 返回的列表复制为可变 ArrayList 再格式化，避免 Cleanroom 实时补全或 Tab 补全时遇到不可变列表（如 /flarec）抛出 UnsupportedOperationException"})
    @Config.Name("Enable ClientCommandHandler AutoComplete Fix")
    @Config.RequiresMcRestart
    public static boolean enableClientCommandAutoCompleteFix = true;

    @Config.Comment({"是否修复 Farmer's Future Delight (未世之乐) 的粗矿矿辞兼容污染",
            "1) rawOreMode=DISABLED 时跳过 FFDRawOreOreDictionaryCompat.register()，避免无条件注册外部矿辞与双向合并别名矿辞（导致 JAOPCA 生成重复材料）",
            "2) 即使开启粗矿模式，也禁止将 thaumcraft:quicksilver 注册为 ingotCinnabar，避免 JAOPCA 将朱砂误识别为 INGOT 材料"})
    @Config.Name("Enable FFD RawOre OreDict Compat Fix")
    @Config.RequiresMcRestart
    public static boolean enableFFDRawOreOreDictFix = true;

    @Config.Comment({"是否让 Torchmaster 的巨型火把阻止未世之乐的幻翼自然生成",
            "按幻翼生成点判定，X、Z 方向各沿用 MegaTorchRange，忽略 Y 轴高度"})
    @Config.Name("Enable FFD Phantom Mega Torch Protection")
    @Config.RequiresMcRestart
    public static boolean enableFFDPhantomMegaTorchProtection = true;

    @Config.Comment({"是否跳过 Music Triggers 启动时注册 Twitch 远程音频源",
            "避免 LavaPlayer 的 TwitchStreamAudioSourceManager 在 init 阶段主线程同步请求 www.twitch.tv（约 1 秒启动阻塞）"})
    @Config.Name("Disable MusicTriggers Twitch Remote Source")
    @Config.RequiresMcRestart
    public static boolean disableMusicTriggersTwitchSource = true;

    @Config.Comment({"是否将 ExtraUtils2 的 MachineInit.onOreRegister 从 O(N^2) 全量矿辞遍历与正则编译优化为 O(1) 增量匹配",
            "消除启动阶段大量矿辞注册（JAOPCA / CraftTweaker）触发的约 3 秒卡顿与数 GB 正则对象分配，保留全部原有粉碎机配方"})
    @Config.Name("Enable ExtraUtils2 OreDict Optimization")
    @Config.RequiresMcRestart
    public static boolean enableExtraUtils2OreDictOptimization = true;

    @Config.Comment({"是否为 ZenUtils / CodeChickenLib / RecurrentComplex 的只读 JAR 扫描启用 accessMode=readOnly ZipFileSystem",
            "避免 JDK 23+ 在 Windows 上打开每个模组 JAR 时调用 Files.isWritable -> GetVolumePathName0（合计可减少约 1.5~1.8 秒 I/O 开销）"})
    @Config.Name("Enable Read-Only ZipFileSystem Optimization")
    @Config.RequiresMcRestart
    public static boolean enableReadOnlyZipFileSystem = true;

    @Config.Comment({"是否在 JAOPCA (NightConfig) 保存配置文件前先在内存中比对字节内容，若与磁盘已有文件完全一致则跳过截断与重写",
            "消除启动阶段反复重写上百个未变更 TOML 配置文件带来的 Windows 磁盘 I/O 开销"})
    @Config.Name("Enable JAOPCA Skip Unchanged Config Write")
    @Config.RequiresMcRestart
    public static boolean enableJAOPCASkipUnchangedConfigWrite = true;

    @Config.Comment({"是否将 SolarFlux 的 Thaumcraft 要素追加 (CompatThaumcraft.insertAspect) 延后到 LoadComplete 阶段在后台线程执行",
            "避免在 postInit 主线程触发全服合成表递归要素计算，同时避免被 ThaumicSpeedup 清空覆盖"})
    @Config.Name("Enable SolarFlux Async Thaumcraft Aspects")
    @Config.RequiresMcRestart
    public static boolean enableSolarFluxAsyncThaumcraftAspects = true;

    @Config.Comment({"是否为 ThermalExpansion 锯木机初始化 (SawmillManager.initialize) 预过滤单输入合成表",
            "避免每个 logWood 变体都遍历全服 2 万+ 合成表"})
    @Config.Name("Enable ThermalExpansion Sawmill Recipe Filter")
    @Config.RequiresMcRestart
    public static boolean enableThermalExpansionSawmillOptimization = true;

    @Config.Comment({"是否跳过星辉魔法 (AstralSorcery) 在 PreInit 阶段注册监听器时触发的首次重复贴图预加载",
            "保留 PreInit 结束后正式资源重载中的完整贴图预加载，减少重复解码耗时且不影响游戏内流畅度"})
    @Config.Name("Enable AstralSorcery PreInit Reload Skip")
    @Config.RequiresMcRestart
    public static boolean enableAstralPreInitReloadSkip = true;

    @Config.Comment({"是否为交错次元 (TheBetweenlands) 浸泡锅配方 SteepingPotRecipes.containsInput 缓存 Ingredient 数组",
            "避免每次查询物品 Tooltip（尤其是 HEI 构建 Tooltip 搜索索引期间）反复构造临时 Ingredient 触发 WeakHashMap 锁竞争"})
    @Config.Name("Enable Betweenlands SteepingPot Tooltip Optimization")
    @Config.RequiresMcRestart
    public static boolean enableBetweenlandsSteepingPotTooltipOptimization = true;

    @Config.Comment({"是否优化 EnderCore / EnderIO 的物品 Tooltip 查询热点",
            "1) FluidUtil.getFluidTypeFromItem 先检查原 ItemStack 的流体能力，避免对 99% 非流体物品无条件 stack.copy() 并重复触发 gatherCapabilities",
            "2) SagMillRecipeManager.getGrindballFromStack 建立按 Item 的 O(1) 索引，消除每个物品线性遍历研磨球触发 Things WeakHashMap 扩容",
            "3) TooltipHandlerBurnTime 在非 GUI 且关闭熔炉燃料提示时提前跳过燃烧时间查询"})
    @Config.Name("Enable EnderCore Tooltip Optimization")
    @Config.RequiresMcRestart
    public static boolean enableEnderCoreTooltipOptimization = true;

    @Config.Comment({"是否为邪恶工艺 (EvilCraft) BroomPartRegistry.getPartFromItem 建立按 Item 的 O(1) 索引",
            "避免 HEI Tooltip 索引构建与物品悬停时为每个物品线性遍历全部扫帚部件注册表，保留完全一致的物品与 NBT 匹配顺序"})
    @Config.Name("Enable EvilCraft Broom Tooltip Optimization")
    @Config.RequiresMcRestart
    public static boolean enableEvilCraftBroomTooltipOptimization = true;

    @Config.Comment({"是否为交错次元 (TheBetweenlands) ItemTooltipHandler 涉及的配方表建立按 Item 的 O(1) 索引",
            "覆盖堆肥桶 (CompostRecipe)、研钵 (PestleAndMortarRecipe，并消除无效 ItemStack.copy())、活化器 (AnimatorRecipe)、净化器 (PurifierRecipe) 与浸泡锅 (SteepingPotRecipes)"})
    @Config.Name("Enable Betweenlands Tooltip Recipe Index Optimization")
    @Config.RequiresMcRestart
    public static boolean enableBetweenlandsTooltipOptimization = true;

    @Config.Comment({"是否优化 Bookshelf ItemStackMap 与 ItemStages StageCompare 的物品阶段查表",
            "1) ItemStackMap 对按 Item 相等的比较器维护按 Item 分桶的 O(1) 索引，消除大量 removeItemStage/get/containsKey 引起的 O(R*M) 全表扫描",
            "2) StageCompare.isValid 先校验 StackUtils.areStacksSimilar 再检测 NBT，避免对不匹配物品触发 NBTTagCompound.getKeySet() 与 LoliTagMap 开销"})
    @Config.Name("Enable ItemStages Lookup Optimization")
    @Config.RequiresMcRestart
    public static boolean enableItemStagesLookupOptimization = true;

    @Config.Comment({"是否优化 ModTweaker 匠魂浇筑配方注册监听 (Casting.onTinkerRegister)",
            "按待移除产物 Item 建索引并使用无拷贝匹配包装，消除每条浇筑配方循环内反复 ItemStack.copy() 触发的 OnlyOneItem 与 NBT 克隆开销"})
    @Config.Name("Enable ModTweaker Casting Register Optimization")
    @Config.RequiresMcRestart
    public static boolean enableModTweakerCastingOptimization = true;

    @Config.Comment({"是否优化 CraftTweaker 合成表批量删除 (ActionRemoveRecipesNoIngredients / ActionRemoveRecipeByRecipeName)",
            "1) ActionRemoveRecipesNoIngredients 将待删输出按 Item 分桶，将 O(Recipes*Outputs) 降至 O(Recipes+Outputs)",
            "2) ActionRemoveRecipeByRecipeName 直接按 ResourceLocation 在 ForgeRegistries.RECIPES 中 O(1) 定位"})
    @Config.Name("Enable CraftTweaker Recipe Removal Optimization")
    @Config.RequiresMcRestart
    public static boolean enableCraftTweakerRecipeRemovalOptimization = true;

    @Config.Comment({"是否为神秘时代6 (Thaumcraft) ThaumcraftCraftingManager.generateTagsFromCraftingRecipes 建立按产物 (Item, meta) 的配方索引",
            "消除 ThaumicAdditions 等附属模组在 postInit 推导要素时反复全表扫描全部合成配方与 HashBiMap 查询，兼容 ThaumicSpeedup 多线程"})
    @Config.Name("Enable Thaumcraft Crafting Aspect Index")
    @Config.RequiresMcRestart
    public static boolean enableThaumcraftCraftingAspectIndex = true;

    @Config.Comment({"是否优化 UniDict 的矿辞后缀匹配 (UniOreDictionary.getThoseThatMatches)",
            "将数百种金属拼接而成的巨型 (A|B|...)$ 正则回溯替换为等价的反向后缀 Trie，保留完全一致的最长后缀匹配语义"})
    @Config.Name("Enable UniDict Suffix Regex Optimization")
    @Config.RequiresMcRestart
    public static boolean enableUniDictRegexOptimization = true;

    @Config.Comment({"是否优化交错次元 (TheBetweenlands) RecipeRegistry.overrideConflictingRecipes 冲突检测",
            "按原料槽数、空槽位位掩码与单物品预检剪枝 99%+ 无关配方对，保留完全一致的覆盖结果"})
    @Config.Name("Enable Betweenlands Recipe Conflict Optimization")
    @Config.RequiresMcRestart
    public static boolean enableBetweenlandsRecipeConflictOptimization = true;

    @Config.Comment({"是否优化核电工艺 (NuclearCraft) RecipeHelper.validFluids 有效流体表计算",
            "由 O(全服流体 * 配方) 改为直接从配方流体原料反向收集，兼容自定义 IFluidIngredient 与 GroovyScript 重载"})
    @Config.Name("Enable NuclearCraft Valid Fluids Optimization")
    @Config.RequiresMcRestart
    public static boolean enableNuclearCraftValidFluidsOptimization = true;

    @Config.Comment({"是否缓存匠魂 TinkerRegistry.getTools() 不可变集合视图，并为 ToolPart.canUseMaterial 建立按部件过滤的 PartMaterialType 索引",
            "消除每次查询部件可用材料时重复执行 ImmutableSet.copyOf(tools) 与全工具遍历"})
    @Config.Name("Enable TConstruct Tool Registry Cache")
    @Config.RequiresMcRestart
    public static boolean enableTinkerToolCache = true;

    @Config.Comment({"加速匠魂怀古初次启动或重建矿辞熔炼缓存时的配方扫描",
            "扫描时为矿辞候选和已有熔炼配方建立临时索引"})
    @Config.Name("Enable TConstruct Oredict Melting Optimization")
    @Config.RequiresMcRestart
    public static boolean enableTinkerOredictMeltingOptimization = true;

    @Config.Comment({"优化匠魂部件熔炼/浇筑配方的内存占用",
            "1) 将按材料展开的“部件/碎片做模具”配方合并为每部件每模具流体 1 条通用匹配配方",
            "2) 池化只读模具与无 NBT 流体栈，并用轻量单物品 NBT 匹配替代 RecipeMatch.ItemCombination",
            "3) 在 HEI 加载期间共享匠魂冶炼炉、TComplement 焦黑熔炉/高炉与浇筑台 Wrapper 的只读列表并消除重复 FluidStack.copy()"})
    @Config.Name("Enable TConstruct Recipe Memory Optimization")
    @Config.RequiresMcRestart
    public static boolean enableTinkerRecipeMemoryOptimization = true;

    @Config.Comment({"在 JEI 中隐藏使用黏土模具铸造工具部件的展示页",
            "游戏内黏土模具铸造与黏土模具制作配方均可用"})
    @Config.Name("Hide TConstruct Clay Cast Tool Parts In JEI")
    @Config.RequiresMcRestart
    public static boolean hideTinkerClayCastToolPartsInJei = true;

    @Config.Comment({"是否缓存 Chisels & Bits 的 ReflectionHelperBlock 方法名解析与 BlockBitInfo.getDeclaringClass 类级结果",
            "消除启动期数百次 Throwable 栈填充与 NoSuchMethodException 反射异常"})
    @Config.Name("Enable ChiselsAndBits BlockBitInfo Cache")
    @Config.RequiresMcRestart
    public static boolean enableChiselsAndBitsReflectionCache = true;

    @Config.Comment({"是否为 B.A.S.E DirectoryResourcePack 与 ResourceLoader 目录型资源包建立内存文件路径索引，资源重载时更新"})
    @Config.Name("Enable Directory ResourcePack Index")
    @Config.RequiresMcRestart
    public static boolean enableDirectoryResourcePackOptimization = true;

    @Config.Comment({"是否优化 Headcrumbs VIPHandler.init 的类发现方式",
            "改为仅扫描 Headcrumbs 自身 JAR 内的 ganymedes01.headcrumbs.entity.vip 包，避免 Guava ClassPath.from() 遍历全部 JAR"})
    @Config.Name("Enable Headcrumbs VIP Scan Optimization")
    @Config.RequiresMcRestart
    public static boolean enableHeadcrumbsVIPScanOptimization = true;

    @Config.Comment({"是否将 Isorropia Config.initOreDictionary 的 O(N^2) 矿辞双层遍历优化为 O(N) 哈希查表",
            "单次获取 OreDictionary.getOreNames() 并预建 ore* 索引"})
    @Config.Name("Enable Isorropia OreDict Optimization")
    @Config.RequiresMcRestart
    public static boolean enableIsorropiaOreDictOptimization = true;

    @Config.Comment({"是否优化 ZenUtils 日志过滤与文件写入 (LogOption / ZenUtilsFileLogger)",
            "1) LogOption.isBlock 在 filters 为空或仅含 RegexLogFilter 时跳过 ScriptPosition.current() 堆栈抓取",
            "2) ZenUtilsFileLogger 使用 64 KiB 缓冲写入替代逐行 autoFlush 与 printf/无格式码正则替换，并在报错、命令、脚本加载结束与 JVM 退出时自动刷盘"})
    @Config.Name("Enable ZenUtils Logger Optimization")
    @Config.RequiresMcRestart
    public static boolean enableZenUtilsLoggerOptimization = true;

    @Config.Comment({"将 Lycanites Mobs 的 OBJ 模型改为首次渲染时按需懒加载",
            "避免启动阶段在主线程同步解析上百个生物模型"})
    @Config.Name("Enable Lycanites Lazy OBJ Models")
    @Config.RequiresMcRestart
    public static boolean enableLycanitesLazyObjModels = true;

    @Config.Comment({"将深渊国度死灵之书页面图标校验改为轻量检查",
            "避免启动期对每页图标执行完整 ImageIO PNG 软解并立即丢弃 BufferedImage"})
    @Config.Name("Enable AbyssalCraft NecroData Verify Optimization")
    @Config.RequiresMcRestart
    public static boolean enableAbyssalCraftNecroVerifyOptimization = true;

    @Config.Comment({"修复 End Reborn 的末地矿石/晶簇生成级联区块加载问题",
            "1) 为 OreGen.runLormyteGenerator 补齐 +8/+8 区块填充偏移，避免向未加载的 (cx-1)/(cz-1) 邻块越界",
            "2) 为 WorldGenLormyte.generate 的方块检查增加 isBlockLoaded 守卫，彻底阻断未加载邻块级联生成"})
    @Config.Name("Enable EndReborn Cascading Worldgen Fix")
    @Config.RequiresMcRestart
    public static boolean enableEndRebornCascadingFix = true;

    @Config.Comment({"是否启用伤害曲线检测器（Damage Trace）及其相关 Mixin 与物品",
            "仅用于伤害计算链路调试；默认关闭，避免在日常游玩时对全局 EventBus.post 与实体受伤流程产生额外性能开销或兼容问题"})
    @Config.Name("Enable Damage Trace")
    @Config.RequiresMcRestart
    public static boolean enableDamageTrace = false;

    static {
        ConfigAnytime.register(GCTMixinConfig.class);
    }
}
