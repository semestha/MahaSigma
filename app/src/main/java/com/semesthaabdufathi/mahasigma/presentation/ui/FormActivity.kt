package com.semesthaabdufathi.mahasigma.presentation.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.semesthaabdufathi.mahasigma.MahaSigmaApp
import com.semesthaabdufathi.mahasigma.R
import com.semesthaabdufathi.mahasigma.databinding.ActivityFormBinding
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.ActionUiState
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.DetailUiState
import com.semesthaabdufathi.mahasigma.presentation.viewmodel.MahasiswaViewModel
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MAHASISWA_ID = "extra_mahasiswa_id"
    }

    private lateinit var binding: ActivityFormBinding
    private lateinit var viewModel: MahasiswaViewModel
    private var mahasiswaId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val initialBottomMargin =
            (binding.layoutBottomAction.layoutParams as ConstraintLayout.LayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootForm) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomOffset = maxOf(systemBars.bottom, imeInsets.bottom)

            binding.layoutFormHeader.setPadding(
                binding.layoutFormHeader.paddingLeft,
                systemBars.top + resources.getDimensionPixelSize(R.dimen.spacing_md),
                binding.layoutFormHeader.paddingRight,
                binding.layoutFormHeader.paddingBottom
            )

            val params =
                binding.layoutBottomAction.layoutParams as ConstraintLayout.LayoutParams
            params.bottomMargin = initialBottomMargin + bottomOffset
            binding.layoutBottomAction.layoutParams = params

            binding.scrollForm.setPadding(
                binding.scrollForm.paddingLeft,
                binding.scrollForm.paddingTop,
                binding.scrollForm.paddingRight,
                bottomOffset + (resources.displayMetrics.density * 104f).toInt()
            )
            insets
        }

        val appContainer = (application as MahaSigmaApp).container
        viewModel = ViewModelProvider(
            this,
            appContainer.provideViewModelFactory()
        )[MahasiswaViewModel::class.java]

        mahasiswaId = intent.getStringExtra(EXTRA_MAHASISWA_ID)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finishWithTransition()
            }
        })

        setupMode()
        setupListeners()
        observeStates()

        mahasiswaId?.let { id ->
            viewModel.loadMahasiswaById(id)
        }
    }

    private fun setupMode() {
        if (mahasiswaId != null) {
            binding.tvFormTitle.text = getString(R.string.form_title_edit)
            binding.tvFormSubtitle.text = getString(R.string.form_subtitle_edit)
        } else {
            binding.tvFormTitle.text = getString(R.string.form_title_add)
            binding.tvFormSubtitle.text = getString(R.string.form_subtitle_add)
        }
        binding.btnSimpan.text = getString(R.string.action_save)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finishWithTransition()
        }

        binding.etEmail.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitMahasiswaForm()
                true
            } else {
                false
            }
        }

        binding.btnSimpan.setOnClickListener {
            submitMahasiswaForm()
        }
    }

    private fun submitMahasiswaForm() {
        val mahasiswaInput = Mahasiswa(
            id = mahasiswaId.orEmpty(),
            nim = binding.etNim.text?.toString().orEmpty(),
            nama = binding.etNama.text?.toString().orEmpty(),
            jurusan = binding.etJurusan.text?.toString().orEmpty(),
            angkatan = binding.etAngkatan.text?.toString().orEmpty(),
            email = binding.etEmail.text?.toString().orEmpty()
        )

        val id = mahasiswaId
        if (id != null) {
            viewModel.updateMahasiswa(id, mahasiswaInput)
        } else {
            viewModel.createMahasiswa(mahasiswaInput)
        }
    }

    private fun observeStates() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.detailState.collect { state ->
                        when (state) {
                            is DetailUiState.Idle -> Unit
                            is DetailUiState.Loading -> {
                                setLoadingUi(true)
                            }
                            is DetailUiState.Success -> {
                                setLoadingUi(false)
                                val mhs = state.mahasiswa
                                binding.etNim.setText(mhs.nim)
                                binding.etNama.setText(mhs.nama)
                                binding.etJurusan.setText(mhs.jurusan)
                                binding.etAngkatan.setText(mhs.angkatan)
                                binding.etEmail.setText(mhs.email)
                            }
                            is DetailUiState.Error -> {
                                setLoadingUi(false)
                                Toast.makeText(this@FormActivity, state.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.actionState.collect { state ->
                        when (state) {
                            is ActionUiState.Idle -> Unit
                            is ActionUiState.Loading -> {
                                setLoadingUi(true)
                            }
                            is ActionUiState.Success -> {
                                setLoadingUi(false)
                                Toast.makeText(this@FormActivity, state.message, Toast.LENGTH_SHORT).show()
                                viewModel.resetActionState()
                                setResult(RESULT_OK)
                                finishWithTransition()
                            }
                            is ActionUiState.Error -> {
                                setLoadingUi(false)
                                Toast.makeText(this@FormActivity, state.message, Toast.LENGTH_LONG).show()
                                viewModel.resetActionState()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setLoadingUi(isLoading: Boolean) {
        binding.progressBarForm.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSimpan.text = getString(
            if (isLoading) R.string.action_saving else R.string.action_save
        )
        binding.etNim.isEnabled = !isLoading
        binding.etNama.isEnabled = !isLoading
        binding.etJurusan.isEnabled = !isLoading
        binding.etAngkatan.isEnabled = !isLoading
        binding.etEmail.isEnabled = !isLoading
        binding.btnSimpan.isEnabled = !isLoading
    }

    private fun finishWithTransition() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}