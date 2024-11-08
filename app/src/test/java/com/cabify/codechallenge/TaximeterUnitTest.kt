package com.cabify.codechallenge

import com.cabify.codechallenge.taximeter.TaximeterViewModel
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ViewModelUnitTest {
    @Test
    fun assertWhenStartIsPressedThenTaximeterIsStarted() {
        val taximeterViewModel = TaximeterViewModel()
        taximeterViewModel.startRide()
        assertEquals(taximeterViewModel.currentFare, true)
    }
}