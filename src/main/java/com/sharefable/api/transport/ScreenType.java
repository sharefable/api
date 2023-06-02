package com.sharefable.api.transport;
@GenerateTSDef
public enum ScreenType {
    SerDom(1), Img(2);
    public final Integer type;

    ScreenType(Integer type) {
        this.type = type;
    }
}
