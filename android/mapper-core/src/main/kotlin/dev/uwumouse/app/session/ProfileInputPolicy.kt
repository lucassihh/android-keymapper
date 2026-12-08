package dev.uwumouse.app.session

import dev.uwumouse.app.profile.PreparedProfile

/** Classifies a prepared profile's inputs without capture, Android events or storage. */
object ProfileInputPolicy {
    fun consumesKey(profile: PreparedProfile, code: Int, textMode: Boolean,
                    temporaryCameraSuspended: Boolean = false): Boolean {
        if (code <= 0) return false
        val shortcuts = profile.profile.shortcuts
        // Session controls stay available even while the game receives text input.
        if (code == shortcuts.stop || code == shortcuts.edit) return true
        if (profile.bindings.cameraMappingEnabled &&
            (code == shortcuts.cameraToggle || code == profile.profile.camera.suspendKey)) return true
        // The native fast path maps gameplay keys while camera aim is active. During a
        // temporary camera hold, ingress falls back to the main-thread path; preserve the
        // same mapping semantics instead of letting cursor text mode swallow WASD/actions.
        return (!textMode || temporaryCameraSuspended) && profile.bindings.handlesKey(code)
    }

    fun consumesButton(profile:PreparedProfile,code:Int,cursorMode:Boolean,
                       pointerTransitionPending:Boolean):Boolean {
        if(code !in listOf(1,2,4,8,16,32,64)) return false
        // Own both edges of the temporary hold in every pointer mode, including its transition.
        if(profile.bindings.cameraMappingEnabled && code==profile.profile.camera.suspendMouseButton) return true
        if(cursorMode && !pointerTransitionPending)
            return profile.cursorActions.any { it.triggerKind=="mouse" && it.code==code }
        return profile.bindings.handlesButton(code)
    }
}
