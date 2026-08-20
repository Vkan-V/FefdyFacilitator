package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.FefdyTeacherApplication.Companion.prefixurl
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.DialogAttachmentPreviewBinding

/**
 * Full-attachment viewer: one file at a time in a WebView, Prev/Next pages
 * through file_url. Images load directly (WebView renders them natively);
 * pdf/doc route through Google Docs Viewer's embedded mode so they render
 * with no native Office/PDF app required.
 */
class AttachmentPreviewDialog(
    context: Context,
    private val fileUrls: List<String>
) : Dialog(context) {

    private lateinit var binding: DialogAttachmentPreviewBinding
    private var currentIndex = 0

    private fun resolveUrl(path: String): String {
        return if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            prefixurl.trimEnd('/') + "/" + path.trimStart('/')
        }
    }

    private fun viewerUrlFor(path: String): String {
        val fullUrl = resolveUrl(path)
        val isDocOrPdf = path.contains(".pdf", ignoreCase = true) ||
                path.contains(".doc", ignoreCase = true)
        return if (isDocOrPdf) {
            "https://docs.google.com/viewer?url=${Uri.encode(fullUrl)}&embedded=true"
        } else {
            fullUrl
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DialogAttachmentPreviewBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        binding.closeButton.setOnClickListener { dismiss() }

        binding.webView.settings.javaScriptEnabled = true
        binding.webView.settings.loadWithOverviewMode = true
        binding.webView.settings.useWideViewPort = true
        binding.webView.settings.builtInZoomControls = true
        binding.webView.settings.displayZoomControls = false
        binding.webView.settings.cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE

        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                // Ignore the intermediate about:blank reset - only the real
                // target URL finishing counts as "done".
                if (url != "about:blank") {
                    finishLoading()
                }
            }

            override fun onReceivedError(
                view: WebView,
                request: android.webkit.WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                super.onReceivedError(view, request, error)
                finishLoading()
            }
        }

        binding.prevButton.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                loadCurrent()
            }
        }

        binding.nextButton.setOnClickListener {
            if (currentIndex < fileUrls.size - 1) {
                currentIndex++
                loadCurrent()
            }
        }

        loadCurrent()
    }

    private fun loadCurrent() {
        if (fileUrls.isEmpty()) {
            dismiss()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.pageIndicator.text = "${currentIndex + 1} / ${fileUrls.size}"
        binding.prevButton.isEnabled = false
        binding.nextButton.isEnabled = false

        val targetUrl = viewerUrlFor(fileUrls[currentIndex])

        // Force a real reset between files - loadUrl() straight to another
        // Google Docs Viewer URL sometimes leaves the previous file rendered
        // because the viewer's own JS doesn't reinitialize cleanly in-place.
        binding.webView.stopLoading()
        binding.webView.loadUrl("about:blank")
        binding.webView.post {
            binding.webView.loadUrl(targetUrl)
        }
    }

    private fun finishLoading() {
        binding.progressBar.visibility = View.GONE

        val hasPrev = currentIndex > 0
        val hasNext = currentIndex < fileUrls.size - 1

        binding.prevButton.isEnabled = hasPrev
        binding.prevButton.visibility = if (hasPrev) View.VISIBLE else View.INVISIBLE

        binding.nextButton.isEnabled = hasNext
        binding.nextButton.visibility = if (hasNext) View.VISIBLE else View.INVISIBLE
    }


}