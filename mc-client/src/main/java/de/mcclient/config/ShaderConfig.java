package de.mcclient.config;

public class ShaderConfig {

    private float brightness = 70f;
    private float shadow = 45f;
    private float bloom = 30f;
    private float saturation = 60f;
    private float contrast = 50f;
    private boolean enabled = false;

    public float getBrightness() { return brightness; }
    public void setBrightness(float v) { this.brightness = clamp(v); }

    public float getShadow() { return shadow; }
    public void setShadow(float v) { this.shadow = clamp(v); }

    public float getBloom() { return bloom; }
    public void setBloom(float v) { this.bloom = clamp(v); }

    public float getSaturation() { return saturation; }
    public void setSaturation(float v) { this.saturation = clamp(v); }

    public float getContrast() { return contrast; }
    public void setContrast(float v) { this.contrast = clamp(v); }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { this.enabled = e; }

    private float clamp(float v) { return Math.max(0, Math.min(100, v)); }
}
