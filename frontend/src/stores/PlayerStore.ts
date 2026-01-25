import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { getFile } from "../utils/getFile";
import { usePlaylistStore } from "./PlaylistStore";
import { type Track } from "../types/interfaces";

export const usePlayerStore = defineStore("audioplayer", () => {
  const playlistStore = usePlaylistStore();


  // 🎶 Текущий трек (живёт сам по себе)
  const currentTrack = ref<Track | null>(null);
  const currentTrackId = ref<number | null>(null);

  // 🔄 Состояние загрузки треков
  const loadingTracks = ref<Set<number>>(new Set());
  console.log(loadingTracks.value);
  // Кэш для уже загруженных треков
  const audioCache = new Map<number, string>();

  const setCurrentTrack = (track: Track) => {
    currentTrack.value = track;
    currentTrackId.value = track.id;
  };

  // 🗂️ Список треков из текущего плейлиста
  const PLAYLIST_TRACKS = computed(() => playlistStore.getTracks);

  // 🔢 Индекс текущего трека в текущем плейлисте (если есть)
  const currentTrackIndex = computed<number | null>(() => {
    if (!currentTrack.value) return null;
    return PLAYLIST_TRACKS.value.findIndex(
      (t) => t.id === currentTrack.value?.id
    );
  });

  // 🎧 HTMLAudioElement
  const audio = new Audio();

  // Flags
  const wasPlayingBefore = ref(false);
  const isPlaying = ref(false);
  const isSeeking = ref(false);

  // Volume
  const volume = ref(0.1);
  const previousVolume = ref<number | null>(null);
  const isMuted = ref(false);

  // Progress bar
  const currentTime = ref(0);
  const duration = ref(0);

  // Looping
  const isLooping = ref(false);

  // IsFullPlayerBar
  const isFullPlayerBar = ref(false);

  // audio events
  audio.addEventListener("timeupdate", () => {
    currentTime.value = audio.currentTime;
  });

  audio.addEventListener("loadedmetadata", () => {
    duration.value = audio.duration;
  });

  // Audio controls
  const setSrc = (src: string) => {
    audio.src = src;
    audio.load();
  };

  const play = () => {
    audio.play();
    isPlaying.value = true;
  };

  const pause = () => {
    audio.pause();
    isPlaying.value = false;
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

  const launchTrack = (src: string) => {
    setSrc(src);
    audio.volume = volume.value;
    play();
  };

  // ▶️ Запуск трека
  const playTrack = async (track: Track) => {
    setCurrentTrack(track);

    startTrackLoading(track.id);
    pause();
    try {
      const res = await getFile(`${track.audioUrl}`);
      launchTrack(res);
    } finally {
      stopTrackLoading(track.id);
    }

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
    if (nextIndex < PLAYLIST_TRACKS.value.length) {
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

    const isLast = currentTrackIndex.value === PLAYLIST_TRACKS.value.length - 1;

    if (isLast) {
      pause();
    } else {
      nextTrack();
    }
  });

  // 🔊 Volume
  const setVolume = (value: number) => {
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
  const toggleFullPlayerBar = () => {
    isFullPlayerBar.value = !isFullPlayerBar.value;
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
    isFullPlayerBar,
    audioCache,
    loadingTracks,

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
    toggleFullPlayerBar,
    isTrackLoading,
    startTrackLoading,
    stopTrackLoading,
  };
});
