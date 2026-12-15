package com.smd.gctcore.common.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

@Pseudo
@Mixin(targets = "mekanism.common.multiblock.persistence.MultiblockJournal", remap = false)
public abstract class MixinMultiblockJournal {

    @Redirect(
            method = "<init>(Ljava/nio/file/Path;Ljava/lang/String;"
                    + "Lmekanism/common/multiblock/persistence/MultiblockJournal$FaultInjector;"
                    + "Lmekanism/common/multiblock/persistence/MultiblockJournal$FileOperations;)V",
            at = @At(value = "INVOKE", target = "Ljava/nio/channels/FileChannel;tryLock()Ljava/nio/channels/FileLock;"),
            require = 1
    )
    private FileLock gct$allowBackupReads(FileChannel channel) throws IOException {
        // 锁定文件内容之外的固定字节，保持写入互斥，同时允许 AromaBackup 读取空锁文件。
        return channel.tryLock(Long.MAX_VALUE - 1, 1, false);
    }
}
