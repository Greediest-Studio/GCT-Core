package com.smd.gctcore.common.mixin.forbiddenmagicre;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "keletu.forbiddenmagicre.items.ItemMobCrystal", remap = false)
public abstract class MixinItemMobCrystal {

    /**
     * ReForbidden Magic's ItemMobCrystal#getItemStackDisplayName calls
     * EntityList.getClassFromID(nt).toString().substring(41), which throws
     * NullPointerException when an entity ID is unmapped or
     * StringIndexOutOfBoundsException whenever the class name is shorter than 35 chars
     * (e.g. after world entity ID remapping). Resolve the translation key via
     * EntityRegistry instead.
     */
    @SuppressWarnings("deprecation")
    @Inject(
            method = {"func_77653_i", "getItemStackDisplayName"},
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void gctcore$safeGetDisplayName(ItemStack stack, CallbackInfoReturnable<String> cir) {
        if (stack != null && stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag != null && tag.hasKey("mob")) {
                int entityId = tag.getInteger("mob");
                if (entityId >= 0) {
                    Class<? extends Entity> entityClass = EntityList.getClassFromID(entityId);
                    if (entityClass != null) {
                        String mobName = gctcore$resolveEntityName(entityClass);
                        cir.setReturnValue(I18n.translateToLocal("item.mobcrystal.name").replace("%s", mobName).trim());
                        return;
                    }
                }
            }
        }
        cir.setReturnValue(I18n.translateToLocal("item.mobcrystalempty.name").trim());
    }

    @SuppressWarnings("deprecation")
    @Unique
    private static String gctcore$resolveEntityName(Class<? extends Entity> entityClass) {
        EntityEntry entry = EntityRegistry.getEntry(entityClass);
        if (entry != null) {
            String entityName = entry.getName();
            if (entityName != null && !entityName.isEmpty()) {
                String directKey = "entity." + entityName + ".name";
                if (I18n.canTranslate(directKey)) {
                    return I18n.translateToLocal(directKey);
                }
            }
            ResourceLocation registryName = entry.getRegistryName();
            if (registryName != null) {
                if (entityName != null && !entityName.isEmpty()) {
                    String scopedKey = "entity." + registryName.getNamespace() + "." + entityName + ".name";
                    if (I18n.canTranslate(scopedKey)) {
                        return I18n.translateToLocal(scopedKey);
                    }
                }
                String fullKey = "entity." + registryName.toString() + ".name";
                if (I18n.canTranslate(fullKey)) {
                    return I18n.translateToLocal(fullKey);
                }
                String pathKey = "entity." + registryName.getPath() + ".name";
                if (I18n.canTranslate(pathKey)) {
                    return I18n.translateToLocal(pathKey);
                }
            }
            if (entityName != null && !entityName.isEmpty()) {
                return entityName;
            }
        }
        String simpleName = entityClass.getSimpleName();
        if (simpleName.startsWith("Entity") && simpleName.length() > 6) {
            String stripped = simpleName.substring(6);
            String fallbackKey = "entity." + stripped + ".name";
            if (I18n.canTranslate(fallbackKey)) {
                return I18n.translateToLocal(fallbackKey);
            }
            return stripped;
        }
        return simpleName;
    }
}
