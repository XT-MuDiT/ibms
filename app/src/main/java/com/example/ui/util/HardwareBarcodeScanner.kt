package com.example.ui.util

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Pure, unit-testable keystroke burst detector for USB & Bluetooth HID hardware barcode scanners.
 * Hardware scanners typically send characters within 5–35ms each and terminate with Enter or Tab.
 * Slow manual human typing (> maxInterKeyGapMs) is never intercepted as a scanner burst.
 */
class BarcodeBurstDetector(
    private val maxInterKeyGapMs: Long = 65L,
    private val minLength: Int = 4
) {
    private val buffer = StringBuilder()
    private var lastEventMs: Long = 0L

    fun onCharacter(ch: Char, timestampMs: Long): Boolean {
        if (ch.isISOControl()) return false
        if (buffer.isNotEmpty() && (timestampMs - lastEventMs) > maxInterKeyGapMs) {
            buffer.clear()
        }
        buffer.append(ch)
        lastEventMs = timestampMs
        return buffer.length >= 2
    }

    fun onTerminator(timestampMs: Long): String? {
        val code = if (
            buffer.length >= minLength &&
            (timestampMs - lastEventMs) <= maxInterKeyGapMs * 2L
        ) {
            buffer.toString().trim().takeIf { it.length >= minLength }
        } else {
            null
        }
        reset()
        return code
    }

    fun currentBufferLength(): Int = buffer.length

    fun reset() {
        buffer.clear()
        lastEventMs = 0L
    }
}

/**
 * Application-wide hardware barcode event bus fed by MainActivity.dispatchKeyEvent.
 * Active POS / Purchase / ProductEditor screens collect [scans] without popping up the camera.
 */
object HardwareBarcodeBus {
    private val _scans = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val scans: SharedFlow<String> = _scans.asSharedFlow()

    private val detector = BarcodeBurstDetector()
    private var burstCapturedFromExternalDevice = false

    fun emitManualOrCameraScan(code: String) {
        val clean = code.trim()
        if (clean.isNotBlank()) {
            _scans.tryEmit(clean)
        }
    }

    fun hasPhysicalKeyboardAttached(devices: IntArray = InputDevice.getDeviceIds()): Boolean {
        return devices.any { id ->
            val dev = InputDevice.getDevice(id) ?: return@any false
            !dev.isVirtual &&
                (dev.sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
                dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
        }
    }

    /**
     * Inspects Activity key events. Returns true when a completed hardware scanner burst was
     * consumed so focused search/text fields don't also trigger unintended newlines.
     */
    fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return false
        if (event.isSystem) return false

        val device = event.device
        val isExternalHardware = device != null &&
            !device.isVirtual &&
            event.deviceId > 0 &&
            ((device.sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD)

        val now = if (event.eventTime > 0L) event.eventTime else SystemClock.uptimeMillis()

        if (event.keyCode == KeyEvent.KEYCODE_ENTER ||
            event.keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
            event.keyCode == KeyEvent.KEYCODE_TAB
        ) {
            val scanned = detector.onTerminator(now)
            val wasHardwareBurst = burstCapturedFromExternalDevice
            burstCapturedFromExternalDevice = false
            if (scanned != null && wasHardwareBurst) {
                _scans.tryEmit(scanned)
                return true
            }
            return false
        }

        val unicode = event.unicodeChar
        if (unicode != 0) {
            val ch = unicode.toChar()
            if (!ch.isISOControl()) {
                if (!isExternalHardware) {
                    detector.reset()
                    burstCapturedFromExternalDevice = false
                    return false
                }
                detector.onCharacter(ch, now)
                if (detector.currentBufferLength() >= 2) {
                    burstCapturedFromExternalDevice = true
                }
            }
        }
        return false
    }
}
