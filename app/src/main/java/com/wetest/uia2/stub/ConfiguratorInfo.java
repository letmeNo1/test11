package com.wetest.uia2.stub;

import androidx.test.uiautomator.Configurator;

/* loaded from: classes9.dex */
public class ConfiguratorInfo {
    private long _actionAcknowledgmentTimeout;
    private long _keyInjectionDelay;
    private long _scrollAcknowledgmentTimeout;
    private int _uiAutomationFlags;
    private long _waitForIdleTimeout;
    private long _waitForSelectorTimeout;

    public ConfiguratorInfo() {
        Configurator config = Configurator.getInstance();
        this._actionAcknowledgmentTimeout = config.getActionAcknowledgmentTimeout();
        this._keyInjectionDelay = config.getKeyInjectionDelay();
        this._scrollAcknowledgmentTimeout = config.getScrollAcknowledgmentTimeout();
        this._waitForIdleTimeout = config.getWaitForIdleTimeout();
        this._waitForSelectorTimeout = config.getWaitForSelectorTimeout();
        this._uiAutomationFlags = config.getUiAutomationFlags();
    }

    public long getActionAcknowledgmentTimeout() {
        return this._actionAcknowledgmentTimeout;
    }

    public void setActionAcknowledgmentTimeout(long _actionAcknowledgmentTimeout) {
        this._actionAcknowledgmentTimeout = _actionAcknowledgmentTimeout;
    }

    public long getKeyInjectionDelay() {
        return this._keyInjectionDelay;
    }

    public void setKeyInjectionDelay(long _keyInjectionDelay) {
        this._keyInjectionDelay = _keyInjectionDelay;
    }

    public long getScrollAcknowledgmentTimeout() {
        return this._scrollAcknowledgmentTimeout;
    }

    public void setScrollAcknowledgmentTimeout(long _scrollAcknowledgmentTimeout) {
        this._scrollAcknowledgmentTimeout = _scrollAcknowledgmentTimeout;
    }

    public long getWaitForIdleTimeout() {
        return this._waitForIdleTimeout;
    }

    public void setWaitForIdleTimeout(long _waitForIdleTimeout) {
        this._waitForIdleTimeout = _waitForIdleTimeout;
    }

    public long getWaitForSelectorTimeout() {
        return this._waitForSelectorTimeout;
    }

    public void setWaitForSelectorTimeout(long _waitForSelectorTimeout) {
        this._waitForSelectorTimeout = _waitForSelectorTimeout;
    }

    public int getUiAutomationFlags() {
        return this._uiAutomationFlags;
    }

    public void setUiAutomationFlags(int _uiAutomationFlags) {
        this._uiAutomationFlags = _uiAutomationFlags;
    }

    public static void setConfigurator(ConfiguratorInfo info) {
        Configurator config = Configurator.getInstance();
        config.setActionAcknowledgmentTimeout(info.getActionAcknowledgmentTimeout());
        config.setKeyInjectionDelay(info.getKeyInjectionDelay());
        config.setScrollAcknowledgmentTimeout(info.getScrollAcknowledgmentTimeout());
        config.setWaitForIdleTimeout(info.getWaitForIdleTimeout());
        config.setWaitForSelectorTimeout(info.getWaitForSelectorTimeout());
        config.setUiAutomationFlags(info.getUiAutomationFlags());
    }
}
