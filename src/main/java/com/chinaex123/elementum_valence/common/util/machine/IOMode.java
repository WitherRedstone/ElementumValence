package com.chinaex123.elementum_valence.common.util.machine;

/**
 * 某一方向和能力类型的输入输出模式。
 */
public enum IOMode {
    /** 无 */
    NONE,
    /** 仅输入 */
    INPUT,
    /** 仅输出 */
    OUTPUT,
    /** 输入 + 输出 */
    BOTH;

    public IOMode cycle() {
        IOMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public IOMode previous() {
        IOMode[] values = values();
        return values[(this.ordinal() + values.length - 1) % values.length];
    }

    /** 是否允许输入。 */
    public boolean allowsInput() {
        return this == INPUT || this == BOTH;
    }

    /** 是否允许输出。 */
    public boolean allowsOutput() {
        return this == OUTPUT || this == BOTH;
    }
}
