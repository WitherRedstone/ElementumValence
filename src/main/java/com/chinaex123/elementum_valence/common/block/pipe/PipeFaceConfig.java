package com.chinaex123.elementum_valence.common.block.pipe;

import net.minecraft.core.Direction;

/**
 * 管道方块实体的“每面配置”接口。
 * <p>
 * 强制断开的连接保存在方块实体里而不是方块状态里，避免方块状态属性过多。
 */
public interface PipeFaceConfig {
    boolean isFaceDisconnected(Direction direction);

    void setFaceDisconnected(Direction direction, boolean disconnected);
}
