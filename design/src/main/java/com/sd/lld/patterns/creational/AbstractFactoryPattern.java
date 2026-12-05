package com.sd.lld.patterns.creational;

import com.sd.common.T;

/** Abstract Factory: create FAMILIES of related objects without naming concrete classes. */
public class AbstractFactoryPattern {
    interface Button { String render(); }
    interface Checkbox { String render(); }
    interface UiFactory { Button button(); Checkbox checkbox(); }

    static class DarkButton implements Button { public String render() { return "[dark button]"; } }
    static class DarkCheckbox implements Checkbox { public String render() { return "[dark checkbox]"; } }
    static class LightButton implements Button { public String render() { return "[light button]"; } }
    static class LightCheckbox implements Checkbox { public String render() { return "[light checkbox]"; } }

    static class DarkFactory implements UiFactory {
        public Button button() { return new DarkButton(); } public Checkbox checkbox() { return new DarkCheckbox(); }
    }
    static class LightFactory implements UiFactory {
        public Button button() { return new LightButton(); } public Checkbox checkbox() { return new LightCheckbox(); }
    }
    static String screen(UiFactory f) { return f.button().render() + f.checkbox().render(); }

    public static void main(String[] args) {
        T.eq("[dark button][dark checkbox]", screen(new DarkFactory()), "dark family");
        T.eq("[light button][light checkbox]", screen(new LightFactory()), "light family consistent");
    }
}
