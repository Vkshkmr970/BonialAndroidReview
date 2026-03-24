package com.vikash.bonialshelf.presentation

import app.cash.turbine.test
import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.domain.GetBrochuresUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BrochureShelfViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var useCase: GetBrochuresUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        useCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { useCase() } returns Result.success(emptyList())
        val vm = BrochureShelfViewModel(useCase)
        assertEquals(ShelfUiState.Loading, vm.uiState.value)
    }

    @Test
    fun `emits Loading then Success when brochures returned`() = runTest {
        coEvery { useCase() } returns Result.success(listOf(fake(1), fake(2)))
        val vm = BrochureShelfViewModel(useCase)

        vm.uiState.test {
            assertEquals(ShelfUiState.Loading, awaitItem())
            advanceUntilIdle()
            val success = awaitItem() as ShelfUiState.Success
            assertEquals(2, success.brochures.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Success contains exact list from use-case`() = runTest {
        coEvery { useCase() } returns Result.success(listOf(fake(10), fake(20), fake(30)))
        val vm = BrochureShelfViewModel(useCase)
        advanceUntilIdle()

        val state = vm.uiState.value as ShelfUiState.Success
        assertEquals(listOf(10L, 20L, 30L), state.brochures.map { it.id })
    }

    @Test
    fun `emits Empty when use-case returns empty list`() = runTest {
        coEvery { useCase() } returns Result.success(emptyList())
        val vm = BrochureShelfViewModel(useCase)

        vm.uiState.test {
            assertEquals(ShelfUiState.Loading, awaitItem())
            advanceUntilIdle()
            assertEquals(ShelfUiState.Empty, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Error when use-case fails`() = runTest {
        coEvery { useCase() } returns Result.failure(RuntimeException("Timeout"))
        val vm = BrochureShelfViewModel(useCase)

        vm.uiState.test {
            assertEquals(ShelfUiState.Loading, awaitItem())
            advanceUntilIdle()
            val error = awaitItem() as ShelfUiState.Error
            assertEquals("Timeout", error.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry resets to Loading then resolves`() = runTest {
        coEvery { useCase() } returnsMany listOf(
            Result.failure(RuntimeException("first fail")),
            Result.success(listOf(fake(99)))
        )
        val vm = BrochureShelfViewModel(useCase)

        vm.uiState.test {
            assertEquals(ShelfUiState.Loading, awaitItem())
            advanceUntilIdle()
            assertTrue(awaitItem() is ShelfUiState.Error)

            vm.retry()
            assertEquals(ShelfUiState.Loading, awaitItem())
            advanceUntilIdle()
            val success = awaitItem() as ShelfUiState.Success
            assertEquals(99L, success.brochures.first().id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry calls use-case a second time`() = runTest {
        coEvery { useCase() } returns Result.success(emptyList())
        val vm = BrochureShelfViewModel(useCase)
        advanceUntilIdle()
        vm.retry()
        advanceUntilIdle()
        coVerify(exactly = 2) { useCase() }
    }

    private fun fake(id: Long) = Brochure(
        id = id, imageUrl = null, retailerName = "Retailer $id",
        distanceKm = 1.0, isPremium = id % 2L == 0L
    )
}
