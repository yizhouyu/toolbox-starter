package com.example.toolbox.counter

import org.junit.Assert.assertEquals
import org.junit.Test

class CounterTest {
    @Test
    fun startsAtWhatWasSaved() {
        assertEquals(7, Counter(load = { 7 }, save = {}).count)
    }

    @Test
    fun everyTapIsSaved() {
        var stored = 0
        val c = Counter(load = { stored }, save = { stored = it })
        c.plusOne()
        c.plusOne()
        c.plusOne()
        assertEquals(3, c.count)
        assertEquals(3, stored)
    }

    @Test
    fun aNewCounterContinuesFromTheSavedCount() {
        // like opening the app again after a restart: a new Counter reads the same storage
        var stored = 0
        Counter(load = { stored }, save = { stored = it }).apply { plusOne(); plusOne() }
        val again = Counter(load = { stored }, save = { stored = it })
        assertEquals(2, again.count)
        again.plusOne()
        assertEquals(3, stored)
    }
}
