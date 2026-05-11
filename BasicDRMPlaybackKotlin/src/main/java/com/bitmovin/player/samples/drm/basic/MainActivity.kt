package com.bitmovin.player.samples.drm.basic

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.bitmovin.player.api.Player
import com.bitmovin.player.api.drm.WidevineConfig
import com.bitmovin.player.api.playlist.PlaylistApi
import com.bitmovin.player.api.playlist.PlaylistConfig
import com.bitmovin.player.api.playlist.PlaylistOptions
import com.bitmovin.player.api.source.Source
import com.bitmovin.player.api.source.SourceConfig
import com.bitmovin.player.samples.drm.basic.databinding.ActivityMainBinding

private const val DrmSourceUrl = "https://cdn.bitmovin.com/content/assets/art-of-motion_drm/mpds/11331.mpd"
private const val WidevineLicenseUrl = "https://cwip-shaka-proxy.appspot.com/no_auth"
private const val PlaylistItemCount = 30

class MainActivity : AppCompatActivity() {
    private var player: Player? = null
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        player = binding.playerView.player
        binding.nextPlaylistItemButton.setOnClickListener(::nextPlaylistItem)
        initializePlayer()
    }

    override fun onStart() {
        binding.playerView.onStart()
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        binding.playerView.onResume()
    }

    override fun onPause() {
        binding.playerView.onPause()
        super.onPause()
    }

    override fun onStop() {
        binding.playerView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        binding.playerView.onDestroy()
        super.onDestroy()
    }

    private fun initializePlayer() {
        val sources = List(PlaylistItemCount) { index ->
            // Create a new source config
            val sourceConfig = SourceConfig.fromUrl(DrmSourceUrl).apply {
                title = "DRM Item ${index + 1}/$PlaylistItemCount"

                // Attach DRM handling to the source config
                drmConfig = WidevineConfig(WidevineLicenseUrl)
            }

            Source(sourceConfig)
        }

        // Load the playlist
        player?.load(PlaylistConfig(sources, PlaylistOptions()))
    }

    private fun nextPlaylistItem(view: View) {
        player?.playlist?.seekToNextPlaylistItem()
    }
}

private fun PlaylistApi.seekToNextPlaylistItem(time: Double = 0.0) {
    val activeSourceIndex = sources.indexOfFirst { it.isActive }
    if (activeSourceIndex == -1) {
        return
    }

    val nextSourceIndex = activeSourceIndex + 1
    if (nextSourceIndex >= sources.size) {
        return
    }

    seek(sources[nextSourceIndex], time)
}
