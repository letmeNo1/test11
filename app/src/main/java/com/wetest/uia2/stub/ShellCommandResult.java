package com.wetest.uia2.stub;

/* loaded from: classes9.dex */
public class ShellCommandResult {
    public int returnCode;
    public String stderr;
    public String stdout;

    public ShellCommandResult(String stdout, String stderr, int returnCode) {
        this.stdout = stdout;
        this.stderr = stderr;
        this.returnCode = returnCode;
    }

    public String toString() {
        return "ShellCommandResult{stdout='" + this.stdout + "', stderr='" + this.stderr + "', returnCode=" + this.returnCode + '}';
    }
}
