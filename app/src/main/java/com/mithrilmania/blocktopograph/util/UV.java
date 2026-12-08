package com.mithrilmania.blocktopograph.util;

/**
 * Simple wrapper around texture coordinates.
 */
public record UV(int uX, int uY, int vX, int vY) {

    public static UV ab(int uX, int uY, int vX, int vY) {
        return new UV(uX, uY, vX, vY);
    }

}
