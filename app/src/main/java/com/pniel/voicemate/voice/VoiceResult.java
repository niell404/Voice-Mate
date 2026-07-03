package com.pniel.voicemate.voice;

public class VoiceResult {

    private VoiceAction action;
    private String data;

    public VoiceResult(VoiceAction action, String data) {
        this.action = action;
        this.data = data;
    }

    public VoiceAction getAction() {
        return action;
    }

    public String getData() {
        return data;
    }
}