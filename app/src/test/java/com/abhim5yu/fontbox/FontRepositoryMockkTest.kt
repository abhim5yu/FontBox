package com.abhim5yu.fontbox

import android.content.Context
import com.abhim5yu.fontbox.data.local.FontDao
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.data.repository.FontRepository
import com.abhim5yu.fontbox.data.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class FontRepositoryMockkTest {

    private val dao = mockk<FontDao>(relaxed = true)
    private val context = mockk<Context>(relaxed = true)
    private val settings = mockk<SettingsRepository>(relaxed = true)
    private val repository = FontRepository(context, dao, settings)

    private val sample = FontEntity(id = "1", name = "Inter", fileName = "Inter.ttf", filePath = "/tmp/Inter.ttf", sizeBytes = 100)

    @Test
    fun `toggleFavorite flips the flag and persists it`() = runTest {
        repository.toggleFavorite(sample)
        coVerify { dao.upsert(sample.copy(isFavorite = true)) }
    }

    @Test
    fun `rename updates the stored name when font exists`() = runTest {
        coEvery { dao.getById("1") } returns sample
        repository.rename("1", "Inter Display")
        coVerify { dao.upsert(sample.copy(name = "Inter Display")) }
    }

    @Test
    fun `rename does nothing when font is missing`() = runTest {
        coEvery { dao.getById("missing") } returns null
        repository.rename("missing", "New name")
        coVerify(exactly = 0) { dao.upsert(any()) }
    }
}
