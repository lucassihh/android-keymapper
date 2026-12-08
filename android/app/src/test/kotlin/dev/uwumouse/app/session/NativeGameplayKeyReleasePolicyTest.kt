package dev.uwumouse.app.session

import org.junit.Assert.*
import org.junit.Test

class NativeGameplayKeyReleasePolicyTest {
    @Test fun mappedKeyDownSurvivesCameraSuspensionAndPointerTransition() {
        // Keyboard ownership is session-scoped, not camera-pointer-scoped.
        assertTrue(admitsNativeGameplayKeyDown(
            routeGeneration=7L,
            currentGeneration=7L,
            active=true,
            targetConfirmed=true
        ))
    }

    @Test fun oldKeyDownCannotEnterAReplacementSession() {
        assertFalse(admitsNativeGameplayKeyDown(7L,8L,active=true,targetConfirmed=true))
        assertFalse(admitsNativeGameplayKeyDown(7L,7L,active=false,targetConfirmed=true))
        assertFalse(admitsNativeGameplayKeyDown(7L,7L,active=true,targetConfirmed=false))
    }

    @Test fun ownedKeyUpSurvivesTemporaryCameraAndPointerTransitionChanges() {
        // Camera enabled/suspended, cursor mode, and pointer-transition state are not
        // admission inputs for an UP already owned by the native dispatch gate.
        assertTrue(admitsNativeGameplayKeyRelease(
            routeGeneration=7L,
            currentGeneration=7L,
            active=true,
            targetConfirmed=true
        ))
    }

    @Test fun oldKeyUpCannotEnterAReplacementSession() {
        assertFalse(admitsNativeGameplayKeyRelease(7L,8L,active=true,targetConfirmed=true))
    }

    @Test fun keyUpIsRejectedWhenSessionIsInactiveOrTargetIsUnconfirmed() {
        assertFalse(admitsNativeGameplayKeyRelease(7L,7L,active=false,targetConfirmed=true))
        assertFalse(admitsNativeGameplayKeyRelease(7L,7L,active=true,targetConfirmed=false))
    }
}
