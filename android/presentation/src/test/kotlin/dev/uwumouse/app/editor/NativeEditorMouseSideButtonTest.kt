package dev.uwumouse.app.editor

import android.view.KeyEvent
import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class NativeEditorMouseSideButtonTest {
    @Test fun mapsMouseBackAndForwardAliasesToSideButtons() {
        assertEquals(MotionEvent.BUTTON_BACK,
            editorMouseSideButton(KeyEvent.KEYCODE_BACK, mouseDevice=true))
        assertEquals(MotionEvent.BUTTON_FORWARD,
            editorMouseSideButton(KeyEvent.KEYCODE_FORWARD, mouseDevice=true))
    }

    @Test fun doesNotConvertOrdinaryKeyboardNavigationKeysToMouseButtons() {
        assertEquals(0, editorMouseSideButton(KeyEvent.KEYCODE_BACK, mouseDevice=false))
        assertEquals(0, editorMouseSideButton(KeyEvent.KEYCODE_FORWARD, mouseDevice=false))
    }

    @Test fun ignoresUnrelatedKeysFromMouseDevices() {
        assertEquals(0, editorMouseSideButton(KeyEvent.KEYCODE_A, mouseDevice=true))
    }
}
