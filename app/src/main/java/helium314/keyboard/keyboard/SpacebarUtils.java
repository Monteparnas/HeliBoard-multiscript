/*
 * SPDX-License-Identifier: GPL-3.0-only
 */
package helium314.keyboard.keyboard;

import helium314.keyboard.latin.common.Constants;
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode;

/** Maps the right segment of every ordinary spacebar to NNBSP. */
public final class SpacebarUtils {
    public static final float NNBSP_SPLIT_RATIO = 0.75f;

    private SpacebarUtils() {}

    public static boolean isSpacebarCode(final int keyCode) {
        return keyCode == Constants.CODE_SPACE
                || keyCode == KeyCode.CJK_SPACE
                || keyCode == KeyCode.ZWNJ
                || keyCode == KeyCode.KESHIDA;
    }

    public static int outputCode(final int keyCode, final int keyX, final int keyWidth, final int touchX) {
        if (isSpacebarCode(keyCode) && keyWidth > 0
                && touchX >= keyX + Math.round(keyWidth * NNBSP_SPLIT_RATIO)
                && touchX < keyX + keyWidth) {
            return Constants.CODE_NARROW_NO_BREAK_SPACE;
        }
        return keyCode;
    }
}
