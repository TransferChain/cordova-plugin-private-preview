package org.apache.cordova;

public class CordovaPlugin {
    public CordovaInterface cordova;
    protected void pluginInitialize() { }
    public final void start(CordovaInterface value) {
        cordova = value;
        pluginInitialize();
    }
}
