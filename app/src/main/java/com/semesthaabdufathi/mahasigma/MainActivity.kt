package com.semesthaabdufathi.mahasigma

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.semesthaabdufathi.mahasigma.databinding.ActivityMainBinding
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa
import com.semesthaabdufathi.mahasigma.presentation.ui.FormActivity
import com.semesthaabdufathi.mahasigma.presentation.ui.MahasiswaAdapter
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.ActionUiState
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.MahasiswaUiState
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.MahasiswaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private data class MajorCount(
        val major: String,
        val count: Int
    )

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MahasiswaViewModel
    private lateinit var adapter: MahasiswaAdapter

    // Menyimpan daftar terbaru dari state Success untuk agregasi statistik & filter lokal
    private var latestSuccessList: List<Mahasiswa> = emptyList()
    private var selectedAngkatan: String? = null
    private var selectedJurusan: String? = null
    private var hasAnimatedStats = false
    private var loadingStartedAt: Long = 0L

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.loadMahasiswa()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val initialBtnBottomMargin =
            (binding.btnAddMahasiswa.layoutParams as ConstraintLayout.LayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.layoutHeader.setPadding(
                binding.layoutHeader.paddingLeft,
                systemBars.top + resources.getDimensionPixelSize(R.dimen.spacing_md),
                binding.layoutHeader.paddingRight,
                binding.layoutHeader.paddingBottom
            )
            val params =
                binding.btnAddMahasiswa.layoutParams as ConstraintLayout.LayoutParams
            params.bottomMargin = initialBtnBottomMargin + systemBars.bottom
            binding.btnAddMahasiswa.layoutParams = params

            binding.nestedScrollMain.setPadding(
                binding.nestedScrollMain.paddingLeft,
                binding.nestedScrollMain.paddingTop,
                binding.nestedScrollMain.paddingRight,
                systemBars.bottom + (resources.displayMetrics.density * 104f).toInt()
            )
            insets
        }

        val appContainer = (application as MahaSigmaApp).container
        viewModel = ViewModelProvider(
            this,
            appContainer.provideViewModelFactory()
        )[MahasiswaViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        observeStates()

        viewModel.loadMahasiswa()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            onItemClick = { mahasiswa ->
                val intent = Intent(this, FormActivity::class.java).apply {
                    putExtra(FormActivity.EXTRA_MAHASISWA_ID, mahasiswa.id)
                }
                formLauncher.launch(intent)
                @Suppress("DEPRECATION")
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            },
            onDeleteClick = { mahasiswa ->
                showDeleteConfirmationDialog(mahasiswa)
            }
        )

        binding.rvMahasiswa.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupListeners() {
        binding.btnAddMahasiswa.setOnClickListener {
            val intent = Intent(this, FormActivity::class.java)
            formLauncher.launch(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        binding.swipeRefresh.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.dark_primary),
            ContextCompat.getColor(this, R.color.accent_teal)
        )
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadMahasiswa()
        }

        binding.btnRefreshTop.setOnClickListener {
            it.animate().rotationBy(360f).setDuration(420L).start()
            viewModel.loadMahasiswa()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.loadMahasiswa()
        }

        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            binding.btnClearSearch.isVisible = query.isNotEmpty()
            viewModel.searchMahasiswa(query)
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
        }
    }

    private fun showDeleteConfirmationDialog(mahasiswa: Mahasiswa) {
        MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_MahaSigma_MaterialAlertDialog)
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(
                getString(
                    R.string.dialog_delete_message,
                    mahasiswa.nama,
                    mahasiswa.nim
                )
            )
            .setPositiveButton(getString(R.string.dialog_delete_confirm)) { _, _ ->
                viewModel.deleteMahasiswa(mahasiswa.id)
            }
            .setNegativeButton(getString(R.string.dialog_delete_cancel), null)
            .show()
    }

    private suspend fun awaitMinimumShimmerDuration(minDurationMs: Long = 800L) {
        if (loadingStartedAt > 0L) {
            val elapsed = SystemClock.elapsedRealtime() - loadingStartedAt
            if (elapsed < minDurationMs) {
                delay(minDurationMs - elapsed)
            }
            loadingStartedAt = 0L
        }
    }

    private fun observeStates() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is MahasiswaUiState.Loading -> {
                                if (loadingStartedAt == 0L) {
                                    loadingStartedAt = SystemClock.elapsedRealtime()
                                }
                                binding.layoutLoading.visibility = View.VISIBLE
                                binding.layoutStatsSection.visibility = View.GONE
                                binding.rvMahasiswa.visibility = View.GONE
                                binding.layoutEmpty.visibility = View.GONE
                                binding.layoutError.visibility = View.GONE
                                binding.tvResultCount.text =
                                    getString(R.string.student_count_format, 0)
                            }

                            is MahasiswaUiState.Success -> {
                                awaitMinimumShimmerDuration()
                                binding.swipeRefresh.isRefreshing = false
                                binding.layoutLoading.visibility = View.GONE
                                binding.layoutError.visibility = View.GONE

                                val wasHidden = !binding.layoutStatsSection.isVisible
                                binding.layoutStatsSection.visibility = View.VISIBLE
                                if (wasHidden && !hasAnimatedStats) {
                                    hasAnimatedStats = true
                                    binding.layoutStatsSection.startAnimation(
                                        AnimationUtils.loadAnimation(
                                            this@MainActivity,
                                            R.anim.fade_in_up
                                        )
                                    )
                                }

                                latestSuccessList = state.data
                                updateStatisticsAndFilters(state.data)
                                applyLocalCategoryFilters()
                            }

                            is MahasiswaUiState.Empty -> {
                                awaitMinimumShimmerDuration()
                                binding.swipeRefresh.isRefreshing = false
                                binding.layoutLoading.visibility = View.GONE
                                binding.layoutStatsSection.visibility = View.GONE
                                binding.rvMahasiswa.visibility = View.GONE
                                binding.layoutError.visibility = View.GONE
                                binding.layoutEmpty.visibility = View.VISIBLE
                                binding.tvResultCount.text =
                                    getString(R.string.student_count_format, 0)

                                val currentQuery =
                                    binding.etSearch.text?.toString()?.trim().orEmpty()
                                if (state.isSearchResult || currentQuery.isNotEmpty()) {
                                    binding.tvEmpty.text =
                                        getString(R.string.empty_search_title, currentQuery)
                                    binding.tvEmptySubtitle.text =
                                        getString(R.string.empty_search_subtitle)
                                    binding.btnEmptyAction.visibility = View.VISIBLE
                                    binding.btnEmptyAction.text =
                                        getString(R.string.action_reset_search)
                                    binding.btnEmptyAction.setOnClickListener {
                                        binding.etSearch.text?.clear()
                                    }
                                } else {
                                    binding.tvEmpty.text = getString(R.string.empty_data_title)
                                    binding.tvEmptySubtitle.text =
                                        getString(R.string.empty_data_subtitle)
                                    binding.btnEmptyAction.visibility = View.VISIBLE
                                    binding.btnEmptyAction.text =
                                        getString(R.string.action_add_student)
                                    binding.btnEmptyAction.setOnClickListener {
                                        val intent =
                                            Intent(this@MainActivity, FormActivity::class.java)
                                        formLauncher.launch(intent)
                                        @Suppress("DEPRECATION")
                                        overridePendingTransition(
                                            R.anim.slide_in_right,
                                            R.anim.slide_out_left
                                        )
                                    }
                                }
                            }

                            is MahasiswaUiState.Error -> {
                                awaitMinimumShimmerDuration()
                                binding.swipeRefresh.isRefreshing = false
                                binding.layoutLoading.visibility = View.GONE
                                binding.layoutStatsSection.visibility = View.GONE
                                binding.rvMahasiswa.visibility = View.GONE
                                binding.layoutEmpty.visibility = View.GONE
                                binding.layoutError.visibility = View.VISIBLE
                                binding.tvErrorMessage.text = state.message
                                binding.tvResultCount.text =
                                    getString(R.string.student_count_format, 0)
                            }
                        }
                    }
                }

                launch {
                    viewModel.actionState.collect { state ->
                        when (state) {
                            is ActionUiState.Idle -> Unit
                            is ActionUiState.Loading -> {
                                binding.layoutLoading.visibility = View.VISIBLE
                            }

                            is ActionUiState.Success -> {
                                binding.layoutLoading.visibility = View.GONE
                                Toast.makeText(
                                    this@MainActivity,
                                    state.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                                viewModel.resetActionState()
                            }

                            is ActionUiState.Error -> {
                                binding.layoutLoading.visibility = View.GONE
                                Toast.makeText(
                                    this@MainActivity,
                                    state.message,
                                    Toast.LENGTH_LONG
                                ).show()
                                viewModel.resetActionState()
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Menghitung seluruh statistik Bento (Hero Angkatan, Total Mahasiswa, Jumlah Jurusan,
     * dan Top 4 Distribusi Jurusan) dari data state Success di layer presentation.
     */
    private fun updateStatisticsAndFilters(list: List<Mahasiswa>) {
        // 1. Kartu Bento 2 Kolom
        val uniqueMajors = list.map { it.jurusan.trim() }.filter { it.isNotEmpty() }.distinct()
        binding.includeBentoStats.tvStatJurusanCount.text = uniqueMajors.size.toString()
        binding.includeBentoStats.tvStatTotalCount.text = list.size.toString()

        // 2. Hero Card Angkatan (maksimal 7 tahun terbaru)
        val distinctYears = list.map { it.angkatan.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedDescending()
            .take(7)
            .reversed()

        if (selectedAngkatan != null && selectedAngkatan !in distinctYears) {
            selectedAngkatan = null
        }
        renderAngkatanCircles(distinctYears)

        // 3. Kartu Putih Distribusi Jurusan (maksimal 4 jurusan terbanyak)
        val timeStamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        binding.tvBadgeLastUpdate.text = getString(R.string.badge_updated_at, timeStamp)

        val distribution = list
            .filter { it.jurusan.trim().isNotEmpty() }
            .groupingBy { it.jurusan.trim() }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(4)
            .map { MajorCount(it.key, it.value) }

        renderDistributionBars(distribution, list.size)

        // 4. Filter Chip Jurusan ("Semua" + jurusan unik)
        if (selectedJurusan != null && selectedJurusan !in uniqueMajors) {
            selectedJurusan = null
        }
        renderJurusanChips(uniqueMajors.sorted())
    }

    private fun renderAngkatanCircles(years: List<String>) {
        val container = binding.containerAngkatanCircles
        container.removeAllViews()

        binding.tvAngkatanFilterStatus.text = if (selectedAngkatan != null) {
            getString(R.string.section_angkatan_selected, selectedAngkatan)
        } else {
            getString(R.string.section_angkatan_hint)
        }

        val circleSize = resources.getDimensionPixelSize(R.dimen.size_angkatan_circle)
        val touchSize = resources.getDimensionPixelSize(R.dimen.touch_target_min)
        val boldFont = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_bold)

        for (year in years) {
            val isSelected = year == selectedAngkatan
            val shortLabel = if (year.length >= 2) year.takeLast(2) else year

            val slotWrapper = LinearLayout(this).apply {
                layoutParams =
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                minimumHeight = touchSize
                isClickable = true
                isFocusable = true
                contentDescription = getString(R.string.item_angkatan_badge, year)
                setOnClickListener {
                    selectedAngkatan = if (selectedAngkatan == year) null else year
                    renderAngkatanCircles(years)
                    applyLocalCategoryFilters()
                }
            }

            val circleFrame = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(circleSize, circleSize)
                background = ContextCompat.getDrawable(
                    this@MainActivity,
                    if (isSelected) R.drawable.bg_angkatan_selected else R.drawable.bg_angkatan_unselected
                )
            }

            if (isSelected) {
                val checkIcon = ImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        (18 * resources.displayMetrics.density).toInt(),
                        (18 * resources.displayMetrics.density).toInt(),
                        Gravity.CENTER
                    )
                    setImageResource(R.drawable.ic_check_16)
                }
                circleFrame.addView(checkIcon)
            } else {
                val digitText = TextView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                    text = shortLabel
                    textSize = 12f
                    typeface = boldFont
                    setTextColor(
                        ContextCompat.getColor(
                            this@MainActivity,
                            R.color.text_on_dark_primary
                        )
                    )
                }
                circleFrame.addView(digitText)
            }

            val yearCaption = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (4 * resources.displayMetrics.density).toInt()
                }
                text = shortLabel
                textSize = 11f
                typeface = boldFont
                setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        if (isSelected) R.color.accent_mint else R.color.text_on_dark_secondary
                    )
                )
            }

            slotWrapper.addView(circleFrame)
            slotWrapper.addView(yearCaption)
            container.addView(slotWrapper)
        }
    }

    private fun renderDistributionBars(
        distribution: List<MajorCount>,
        totalStudents: Int
    ) {
        val container = binding.containerDistributionBars
        container.removeAllViews()
        if (distribution.isEmpty() || totalStudents <= 0) return

        val boldFont = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_semibold)
        val regularFont = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_medium)
        val barHeight = (14 * resources.displayMetrics.density).toInt()
        val rowSpacing = (10 * resources.displayMetrics.density).toInt()

        distribution.forEachIndexed { index, entry ->
            val row = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (index < distribution.lastIndex) bottomMargin = rowSpacing
                }
                orientation = LinearLayout.VERTICAL
            }

            val labelRow = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvMajorName = TextView(this).apply {
                layoutParams =
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = entry.major
                textSize = 13f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                typeface = regularFont
                setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        R.color.text_on_light_primary
                    )
                )
            }

            val tvMajorCount = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                text = entry.count.toString()
                textSize = 13f
                typeface = boldFont
                setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        R.color.text_on_light_primary
                    )
                )
            }

            labelRow.addView(tvMajorName)
            labelRow.addView(tvMajorCount)

            val trackLayout = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    barHeight
                ).apply {
                    topMargin = (4 * resources.displayMetrics.density).toInt()
                }
                orientation = LinearLayout.HORIZONTAL
                background =
                    ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_pill_bar_track)
                weightSum = totalStudents.toFloat()
            }

            val fillView = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    entry.count.toFloat().coerceAtLeast(0.4f)
                )
                background = ContextCompat.getDrawable(
                    this@MainActivity,
                    if (index % 2 == 0) R.drawable.bg_pill_bar_accent else R.drawable.bg_pill_bar_dark
                )
            }

            trackLayout.addView(fillView)
            row.addView(labelRow)
            row.addView(trackLayout)
            container.addView(row)
        }
    }

    private fun renderJurusanChips(majors: List<String>) {
        val chipGroup = binding.chipGroupJurusan
        chipGroup.setOnCheckedStateChangeListener(null)
        chipGroup.removeAllViews()

        val allChip = createFilterChip(getString(R.string.chip_all), null)
        allChip.isChecked = selectedJurusan == null
        chipGroup.addView(allChip)

        for (major in majors) {
            val chip = createFilterChip(major, major)
            chip.isChecked = selectedJurusan == major
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId == null) {
                selectedJurusan = null
                allChip.isChecked = true
            } else {
                val checkedChip = group.findViewById<Chip>(checkedId)
                selectedJurusan = checkedChip?.tag as? String
            }
            applyLocalCategoryFilters()
        }
    }

    private fun createFilterChip(label: String, majorValue: String?): Chip {
        val chip = Chip(this)
        chip.id = View.generateViewId()
        chip.text = label
        chip.tag = majorValue
        chip.isCheckable = true
        chip.isCheckedIconVisible = false
        chip.chipBackgroundColor = ContextCompat.getColorStateList(this, R.color.selector_chip_bg)
        chip.setTextColor(ContextCompat.getColorStateList(this, R.color.selector_chip_text))
        chip.chipStrokeColor = ContextCompat.getColorStateList(this, R.color.selector_chip_stroke)
        chip.chipStrokeWidth = resources.displayMetrics.density * 1f
        chip.shapeAppearanceModel = chip.shapeAppearanceModel.toBuilder()
            .setAllCornerSizes(resources.getDimension(R.dimen.radius_pill))
            .build()
        chip.chipMinHeight = resources.displayMetrics.density * 40f
        chip.minimumHeight = resources.getDimensionPixelSize(R.dimen.touch_target_min)
        chip.typeface = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_medium)
        return chip
    }

    private fun applyLocalCategoryFilters() {
        val filtered = latestSuccessList.filter { mhs ->
            val matchAngkatan = selectedAngkatan == null ||
                    mhs.angkatan.trim().equals(selectedAngkatan, ignoreCase = true)
            val matchJurusan = selectedJurusan == null ||
                    mhs.jurusan.trim().equals(selectedJurusan, ignoreCase = true)
            matchAngkatan && matchJurusan
        }

        binding.tvResultCount.text = getString(R.string.student_count_format, filtered.size)

        if (filtered.isEmpty()) {
            binding.rvMahasiswa.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = getString(R.string.empty_filter_title)
            binding.tvEmptySubtitle.text = getString(R.string.empty_filter_subtitle)
            binding.btnEmptyAction.visibility = View.VISIBLE
            binding.btnEmptyAction.text = getString(R.string.action_reset_filter)
            binding.btnEmptyAction.setOnClickListener {
                selectedAngkatan = null
                selectedJurusan = null
                updateStatisticsAndFilters(latestSuccessList)
                applyLocalCategoryFilters()
            }
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvMahasiswa.visibility = View.VISIBLE
            adapter.submitList(filtered)
        }
    }
}
