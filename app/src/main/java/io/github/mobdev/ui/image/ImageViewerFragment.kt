package io.github.mobdev.ui.image

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import coil.request.ImageRequest
import com.google.android.material.button.MaterialButton
import io.github.mobdev.R
import io.github.mobdev.ui.main.MainViewModel
import io.github.mobdev.util.ImageUrlFactory
import kotlinx.coroutines.launch

class ImageViewerFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var closeButton: MaterialButton
    private lateinit var imageView: ImageView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.fragment_image_viewer, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindViews(view)
        setupActions()
        observeUiState()
    }

    private fun bindViews(view: View) {
        closeButton = view.findViewById(R.id.btnCloseImage)
        imageView = view.findViewById(R.id.ivFullImage)
        progressBar = view.findViewById(R.id.progressImage)
        errorView = view.findViewById(R.id.tvImageError)
    }

    private fun setupActions() {
        closeButton.setOnClickListener {
            viewModel.closeImage()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val imagePath = state.selectedImagePath ?: return@collect
                    progressBar.isVisible = true
                    errorView.isVisible = false
                    imageView.load(ImageUrlFactory.fullImageUrl(imagePath)) {
                        crossfade(true)
                        listener(
                            onError = { _, _ ->
                                progressBar.isVisible = false
                                errorView.isVisible = true
                            },
                            onSuccess = { _, _ ->
                                progressBar.isVisible = false
                                errorView.isVisible = false
                            }
                        )
                    }
                }
            }
        }
    }
}
