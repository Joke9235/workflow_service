package com.example.workflow.constant;

/**
 * 系统信息，模块ID由启动类设置。
 */
public final class SysInfo {

    private SysInfo() {}

    public static final String MODULE_ID_KEY = "app.module-id";

    /**
     * 默认模块ID，由 {@link #MODULE_ID_KEY} 系统属性覆盖。
     */
    public static String getModuleId() {
        return System.getProperty(MODULE_ID_KEY, "0000000");
    }
}
