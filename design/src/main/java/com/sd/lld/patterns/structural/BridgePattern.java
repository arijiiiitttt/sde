package com.sd.lld.patterns.structural;

import com.sd.common.T;

/** Bridge: decouple abstraction from implementation so both vary independently (M x N -> M + N classes). */
public class BridgePattern {
    interface Device { boolean on(); void toggle(); int volume(); void setVolume(int v); }
    static class Tv implements Device {
        boolean on; int vol = 10;
        public boolean on() { return on; } public void toggle() { on = !on; }
        public int volume() { return vol; } public void setVolume(int v) { vol = Math.max(0, Math.min(100, v)); }
    }
    static class Radio extends Tv { }
    static class Remote {                                 // abstraction holds a reference to implementor
        protected final Device d; Remote(Device d) { this.d = d; }
        void power() { d.toggle(); } void volUp() { d.setVolume(d.volume() + 10); }
    }
    static class AdvancedRemote extends Remote {          // refined abstraction
        AdvancedRemote(Device d) { super(d); } void mute() { d.setVolume(0); }
    }
    public static void main(String[] args) {
        Device tv = new Tv(); AdvancedRemote r = new AdvancedRemote(tv);
        r.power(); r.volUp(); T.eq(20, tv.volume(), "vol up"); r.mute(); T.eq(0, tv.volume(), "mute"); T.check(tv.on(), "on");
        Device radio = new Radio(); new Remote(radio).power(); T.check(radio.on(), "same remote, other device");
    }
}
