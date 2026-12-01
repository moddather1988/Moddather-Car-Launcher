package com.dawly.carlauncher.data.repository

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.provider.MediaStore
import com.dawly.carlauncher.data.model.InstalledApp
import com.dawly.carlauncher.data.model.MediaPlayerState
import com.dawly.carlauncher.data.model.MediaSourceTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LocalAudioTrack(val title: String, val artist: String, val uri: Uri)

class MediaRepository(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var tracks: List<LocalAudioTrack> = emptyList()
    private var currentTrackIndex = 0

    private val radioStations = listOf(
        Pair("إذاعة القرآن الكريم - القاهرة", "بث مباشر • 98.2 FM"),
        Pair("نجوم FM", "بث مباشر • 100.6 FM"),
        Pair("أخبار - الجزيرة الإنجليزية", "بث مباشر • راديو الإنترنت")
    )
    private var currentStationIndex = 0

    private val _mediaState = MutableStateFlow(MediaPlayerState())
    val mediaState: StateFlow<MediaPlayerState> = _mediaState.asStateFlow()

    fun scanLocalAudio() {
        val list = mutableListOf<LocalAudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.TITLE} ASC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                    list.add(
                        LocalAudioTrack(
                            title = cursor.getString(titleCol) ?: "ملف صوتي",
                            artist = cursor.getString(artistCol) ?: "ملفات الجهاز / USB",
                            uri = uri
                        )
                    )
                }
            }
        }
        tracks = list
        if (tracks.isNotEmpty() && _mediaState.value.activeTab == MediaSourceTab.LIBRARY) {
            val first = tracks[0]
            _mediaState.update { it.copy(title = first.title, subtitle = first.artist) }
        }
    }

    fun switchTab(tab: MediaSourceTab) {
        stopPlayer()
        _mediaState.update {
            if (tab == MediaSourceTab.RADIO) {
                val st = radioStations[currentStationIndex]
                it.copy(activeTab = tab, title = st.first, subtitle = st.second, isPlaying = false)
            } else {
                val tr = tracks.getOrNull(currentTrackIndex)
                it.copy(
                    activeTab = tab,
                    title = tr?.title ?: "(001) الفاتحة.MP3",
                    subtitle = tr?.artist ?: "ملفات الجهاز / USB",
                    isPlaying = false
                )
            }
        }
    }

    fun togglePlayPause() {
        val state = _mediaState.value
        if (state.activeTab == MediaSourceTab.RADIO) {
            _mediaState.update { it.copy(isPlaying = !it.isPlaying) }
            return
        }

        if (tracks.isEmpty()) {
            _mediaState.update { it.copy(isPlaying = !it.isPlaying) }
            return
        }

        if (mediaPlayer == null) {
            playTrackAt(currentTrackIndex)
        } else if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            _mediaState.update { it.copy(isPlaying = false) }
        } else {
            mediaPlayer?.start()
            _mediaState.update { it.copy(isPlaying = true) }
        }
    }

    fun next() {
        if (_mediaState.value.activeTab == MediaSourceTab.RADIO) {
            currentStationIndex = (currentStationIndex + 1) % radioStations.size
            val st = radioStations[currentStationIndex]
            _mediaState.update { it.copy(title = st.first, subtitle = st.second) }
        } else if (tracks.isNotEmpty()) {
            currentTrackIndex = (currentTrackIndex + 1) % tracks.size
            playTrackAt(currentTrackIndex)
        }
    }

    fun previous() {
        if (_mediaState.value.activeTab == MediaSourceTab.RADIO) {
            currentStationIndex = if (currentStationIndex > 0) currentStationIndex - 1 else radioStations.lastIndex
            val st = radioStations[currentStationIndex]
            _mediaState.update { it.copy(title = st.first, subtitle = st.second) }
        } else if (tracks.isNotEmpty()) {
            currentTrackIndex = if (currentTrackIndex > 0) currentTrackIndex - 1 else tracks.lastIndex
            playTrackAt(currentTrackIndex)
        }
    }

    private fun playTrackAt(index: Int) {
        val track = tracks.getOrNull(index) ?: return
        stopPlayer()
        runCatching {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, track.uri)
                prepare()
                start()
                setOnCompletionListener { next() }
            }
            _mediaState.update {
                it.copy(title = track.title, subtitle = track.artist, isPlaying = true)
            }
        }
    }

    fun stopPlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    fun loadInstalledApps(): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return pm.queryIntentActivities(intent, 0)
            .map { resolveInfo ->
                InstalledApp(
                    packageName = resolveInfo.activityInfo.packageName,
                    label = resolveInfo.loadLabel(pm).toString(),
                    icon = resolveInfo.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        launchIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launchIntent != null) {
            context.startActivity(launchIntent)
        }
    }
}
