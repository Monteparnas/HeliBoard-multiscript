package helium314.keyboard.keyboard;

import static org.junit.Assert.assertEquals;

import helium314.keyboard.latin.common.Constants;
import org.junit.Test;

public class SpacebarUtilsTest {
    @Test
    public void leftSegmentKeepsOrdinarySpace() {
        assertEquals(Constants.CODE_SPACE, SpacebarUtils.outputCode(Constants.CODE_SPACE, 10, 100, 84));
    }

    @Test
    public void rightSegmentEmitsNarrowNoBreakSpace() {
        assertEquals(Constants.CODE_NARROW_NO_BREAK_SPACE, SpacebarUtils.outputCode(Constants.CODE_SPACE, 10, 100, 85));
    }

    @Test
    public void touchesOutsideTheSpacebarDoNotSplit() {
        assertEquals(Constants.CODE_SPACE, SpacebarUtils.outputCode(Constants.CODE_SPACE, 10, 100, 110));
    }

    @Test
    public void everyRecognizedSpacebarVariantSplits() {
        final int[] spacebarCodes = {
                Constants.CODE_SPACE,
                helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode.CJK_SPACE,
                helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode.ZWNJ,
                helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode.KESHIDA
        };
        for (final int code : spacebarCodes) {
            assertEquals(code, SpacebarUtils.outputCode(code, 10, 100, 84));
            assertEquals(Constants.CODE_NARROW_NO_BREAK_SPACE, SpacebarUtils.outputCode(code, 10, 100, 85));
        }
    }

    @Test
    public void nonSpaceKeysAreUnaffected() {
        assertEquals('a', SpacebarUtils.outputCode('a', 10, 100, 90));
    }
}
