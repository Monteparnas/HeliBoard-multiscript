/*
 * SPDX-License-Identifier: GPL-3.0-only
 */
package helium314.keyboard.keyboard;

import helium314.keyboard.latin.common.Constants;

/** Maps the right segment of every ordinary spacebar to NNBSP. */
public final class SpacebarUtils {
    public static final float NNBSP_SPLIT_RATIO = 0.75f;

    private SpacebarUtils() {}

    public static int outputCode(final int keyCode, final int keyX, final int keyWidth, final int touchX) {
        if (keyCode == Constants.CODE_SPACE && keyWidth > 0
                && touchX >= keyX + Math.round(keyWidth * NNBSP_SPLIT_RATIO)
                && touchX < keyX + keyWidth) {
            return Constants.CODE_NARROW_NO_BREAK_SPACE;
        }
        return keyCode;
    }
}
