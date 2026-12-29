import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { getStreamSource } from "../services/musicApi";
import { trackListening } from "../utils/trackListening";
import { usePlaylistStore } from "./PlaylistStore";
import { type Track } from "../types/interfaces";
import { useAuth } from "../composables/useAuth";
import { usePlaybackProgressStore } from "./PlaybackProgressStore";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";

export const usePlayerStore = defineStore("audioplayer", () => {
  const playlistStore = usePlaylistStore();
  const playback = usePlaybackProgressStore();
  const { token } = useAuth();
  const { error: showError } = useToast();
  let sourceRequest = 0;
  let streamExpiresAt = 0;
  let listening: ReturnType<typeof trackListening> | null = null;
  let lastProgressAt = 0;
  const reloadPositionKey = "playerReloadPosition";

  const saveProgress = (force = false) => {
    const track = currentTrack.value;
    if (!track || !audio.src || isSeeking.value || !Number.isFinite(audio.currentTime)) return;
    const now = Date.now();
    if (!force && now - lastProgressAt < 10_000) return;
    lastProgressAt = now;
    const position = Math.max(0, Math.round(audio.currentTime * 1000));
    const max = track.durationSec > 0 ? Math.round(track.durationSec * 1000) : position;
    void playback.save(track.id, Math.min(position, max));
  };

  // 🎶 Текущий трек (живёт сам по себе)
  const currentTrack = ref<Track | null>(null);
  const currentTrackId = ref<number | null>(null);

  // 🔄 Состояние загрузки треков
  const loadingTracks = ref<Set<number>>(new Set());

  // Кэш для уже загруженных треков
  const audioCache = new Map<number, string>();

  // 🎧 HTMLAudioElement
  const audio = new Audio();

  // Flags
  const wasPlayingBefore = ref(false);
  const isPlaying = ref(false);
  const isSeeking = ref(false);

  // Volume
  const savedVolume = localStorage.getItem("audioVolume");
  const volume = ref(savedVolume ? parseFloat(savedVolume) : 0.3);
  const previousVolume = ref<number | null>(null);
  const isMuted = ref(false);

  // Progress bar
  const currentTime = ref(0);
  const duration = ref(0);

  // Looping
  const isLooping = ref(false);

  // IsMobilePlayerBar
  const isMobilePlayerBar = ref(false);

  // audio events
  audio.addEventListener("timeupdate", () => {
    currentTime.value = audio.currentTime;
    if (isPlaying.value && !isSeeking.value) {
      listening?.sample(audio, token.value);
      saveProgress();
    }
  });

  audio.addEventListener("loadedmetadata", () => {
    duration.value = audio.duration;

  });

  audio.addEventListener("play", () => { isPlaying.value = true; });
  audio.addEventListener("pause", () => {
    isPlaying.value = false;
    listening?.resetSample();
  });
  audio.addEventListener("seeking", () => listening?.resetSample());
  audio.addEventListener("waiting", () => listening?.resetSample());
  audio.addEventListener("error", () => {
    const track = currentTrack.value;
    if (!track || !audio.getAttribute("src")) return;
    if (streamExpiresAt && Date.now() >= streamExpiresAt - 5000) {
      void playTrack(track, Math.round(currentTime.value * 1000), true, true);
    } else if (isPlaying.value) {
      isPlaying.value = false;
      showError("Не удалось продолжить воспроизведение.");
    }
  });
  audio.addEventListener("ended", () => {
    isPlaying.value = false;
    saveProgress(true);
  });

  const setCurrentTrack = (track: Track) => {
    currentTrack.value = track;
    currentTrackId.value = track.id ?? null;
  };

  // 🗂️ Список треков из текущего плейлиста
  const PLAYLIST_TRACKS = computed(() => playlistStore.getTracks);

  // 🔢 Индекс текущего трека в текущем плейлисте (если есть)
  const currentTrackIndex = computed<number | null>(() => {
    if (!currentTrack.value) return null;
    return PLAYLIST_TRACKS.value.findIndex(
      (t) => t.id === currentTrack.value?.id,
    );
  });

  // Audio controls
  const setSrc = (src: string) => {
    audio.src = src;
    audio.load();

  };

  const play = (automatic = false) => {
    if (currentTrack.value && streamExpiresAt && Date.now() >= streamExpiresAt) {
      void playTrack(currentTrack.value, Math.round(currentTime.value * 1000), automatic, true);
      return;
    }
    void audio.play().catch((error: unknown) => {
      if (error instanceof DOMException
          && (error.name === "AbortError" || (automatic && error.name === "NotAllowedError"))) return;
      isPlaying.value = false;
      showError("Не удалось воспроизвести трек.");
    });
  };

  const pause = () => {
    audio.pause();
    isPlaying.value = false;
    saveProgress(true);
  };

  const onEnded = (cb: () => void) => {
    audio.onended = cb;
  };

  // 🔄 Методы для управления состоянием загрузки

  const startTrackLoading = (trackId: number) => {
    loadingTracks.value.add(trackId);
  };

  const stopTrackLoading = (trackId: number) => {
    loadingTracks.value.delete(trackId);
  };

  const isTrackLoading = (trackId: number) => {
    return loadingTracks.value.has(trackId);
  };

  const getSavedVolume = () => {
    const savedVolume = localStorage.getItem("audioVolume");
    if (savedVolume) {
      volume.value = parseFloat(savedVolume);
      audio.volume = volume.value;
    }
  };

  // ▶️ Запуск трека
  const playTrack = async (track: Track, positionMs = 0, automatic = false, renewal = false) => {
    const request = ++sourceRequest;
    startTrackLoading(track.id);
    try {
      const source = await getStreamSource(track.id);
      await playback.begin();
      if (request !== sourceRequest) return;
      getSavedVolume();
      setCurrentTrack(track);
      streamExpiresAt = source.expiresAt;
      if (!renewal) listening = token.value && typeof crypto.randomUUID === "function"
        ? trackListening(track.id, token.value) : null;
      setSrc(source.url);
      audio.currentTime = positionMs / 1000;
      currentTime.value = positionMs / 1000;
      duration.value = track.durationSec;
      isSeeking.value = false;
      lastProgressAt = Date.now();
      if (!automatic) saveProgress(true);
      play(automatic);
    } catch (error) {
      if (request === sourceRequest) showError(getErrorMessage(error).message);
    } finally {
      stopTrackLoading(track.id);
    }
  };

  const rememberReloadPosition = () => {
    const trackId = currentTrackId.value;
    const revision = playback.progress?.revision;
    if (!token.value || !trackId || revision === undefined || !Number.isFinite(audio.currentTime)) return;
    sessionStorage.setItem(reloadPositionKey, JSON.stringify({
      session: token.value.slice(-24), trackId, revision, positionMs: Math.max(0, Math.round(audio.currentTime * 1000)),
    }));
  };

  const restorePlayback = async () => {
    const request = sourceRequest;
    const cached = sessionStorage.getItem(reloadPositionKey);
    sessionStorage.removeItem(reloadPositionKey);
    await playback.refresh();
    const saved = playback.progress;
    if (request !== sourceRequest || currentTrack.value || !saved?.position) return;

    const { track, positionMs } = saved.position;
    let target = positionMs;
    if (cached) {
      try {
        const local = JSON.parse(cached);
        if (local.session === token.value?.slice(-24) && local.trackId === track.id
            && local.revision === saved.revision && Number.isFinite(local.positionMs) && local.positionMs >= 0) {
          target = track.durationSec > 0 ? Math.min(local.positionMs, track.durationSec * 1000) : local.positionMs;
        }
      } catch {
        // Invalid local data falls back to the server position.
      }
    }
    await playTrack(track, target, true);
  };

  // ◀️ Предыдущий трек
  const prevTrack = () => {
    if (currentTrackIndex.value === null) return;

    const prevIndex = currentTrackIndex.value - 1;
    if (prevIndex >= 0) {
      const prev = PLAYLIST_TRACKS.value[prevIndex];
      playTrack(prev);
    }
  };

  // ▶️ Следующий трек
  const nextTrack = () => {
    if (currentTrackIndex.value === null) return;

    const nextIndex = currentTrackIndex.value + 1;

    const hasOwnTracks = PLAYLIST_TRACKS.value.some(
      (track) => track.id === currentTrack.value?.id,
    );

    if (nextIndex < PLAYLIST_TRACKS.value.length && hasOwnTracks) {
      const next = PLAYLIST_TRACKS.value[nextIndex];

      playTrack(next);
    }
  };

  // ⏯️ Пауза / плей
  const togglePlayingTrack = () => {
    isPlaying.value ? pause() : play();
  };

  // Автопереход на следующий
  onEnded(() => {
    if (currentTrackIndex.value === null) return;

    const isLastTrack =
      currentTrackIndex.value === PLAYLIST_TRACKS.value.length - 1;

    if (isLastTrack) {
      pause();
    } else {
      nextTrack();
    }
  });

  // 🔊 Volume
  const setVolume = (value: number) => {
    localStorage.setItem("audioVolume", value.toString());
    volume.value = value;
    audio.volume = value;

    if (volume.value === 0) isMuted.value = true;
  };

  const toggleMuted = () => {
    isMuted.value = !isMuted.value;

    if (previousVolume.value !== null && !isMuted.value) {
      setVolume(previousVolume.value);
    } else {
      previousVolume.value = volume.value;
      setVolume(0);
    }
  };

  // 🔁 Loop
  const toggleLooping = () => {
    isLooping.value = !isLooping.value;
    audio.loop = isLooping.value;
  };

  // togglePlayerBar
  const toggleMobilePlayerBar = () => {
    isMobilePlayerBar.value = !isMobilePlayerBar.value;
  };

  const clearTrack = () => {
    sourceRequest++;
    pause();
    currentTrack.value = null;
    currentTrackId.value = null;
    audio.removeAttribute("src");
    audio.load();
    streamExpiresAt = 0;
    listening = null;
  };

  return {
    // state
    currentTrack,
    currentTrackId,
    currentTrackIndex,
    isPlaying,
    volume,
    audio,
    currentTime,
    duration,
    isLooping,
    isSeeking,
    wasPlayingBefore,
    isMuted,
    PLAYLIST_TRACKS,
    isMobilePlayerBar,
    audioCache,
    loadingTracks,
    rememberReloadPosition,
    saveSeekPosition: () => saveProgress(true),
    restorePlayback,

    // actions
    play,
    pause,
    playTrack,
    setCurrentTrack,
    togglePlayingTrack,
    setVolume,
    toggleMuted,
    toggleLooping,
    prevTrack,
    nextTrack,
    toggleMobilePlayerBar,
    isTrackLoading,
    startTrackLoading,
    stopTrackLoading,
    clearTrack,
  };
});
