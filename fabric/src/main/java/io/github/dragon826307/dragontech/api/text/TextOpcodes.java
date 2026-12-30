package io.github.dragon826307.dragontech.api.text;


/**
 * <p>
 *     规范：1字节长度操作码 + 4字节长度数据长度 + N字节数据
 * </p>
 * <p>
 *     必须遵循此规定，即使数据长度是固定的
 * </p>
 */
public final class TextOpcodes {
    //魔数
    public static final int MAGIC_NUMBER = 0x826307;
    //节点类型
    public static final byte OP_NODE_LITERAL = 0x01;
    public static final byte OP_NODE_TRANSLATABLE = 0x02;
    public static final byte OP_NODE_BUILT_TEXT = 0x03;
    //属性
    public static final byte OP_TRANSLATABLE_VALUES = 0x10;
    public static final byte OP_STYLE_COLOR = 0x11;//N=4
    public static final byte OP_STYLE_FLAGS = 0x12;//N=1
    //事件
    public static final byte OP_STYLE_HOVER_TEXT = 0x20;
    //全局-属性
    public static final byte OP_GLOBAL_COLOR = 0x30;//N=4
    public static final byte OP_GLOBAL_STYLE = 0x31;//N=1
    //全局-事件
    public static final byte OP_GLOBAL_HOVER_TEXT = 0x40;
}
