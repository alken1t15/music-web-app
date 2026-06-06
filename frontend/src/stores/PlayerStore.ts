import { defineStore } from "pinia";
import { computed, ref, watch } from "vue";
import { getFile } from "../utils/getFile";
import { usePlaylistStore } from "./PlaylistStore";
import { type Track } from "../types/interfaces";
import getErrorMessage from "../utils/getErrorMessage";

export const usePlayerStore = defineStore("audioplayer", () => {
  const playlistStore = usePlaylistStore();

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
    localStorage.setItem("currentTime", audio.currentTime.toString());
  });

  audio.addEventListener("loadedmetadata", () => {
    duration.value = audio.duration;
    localStorage.setItem("duration", audio.duration.toString());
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

  const getSavedVolume = () => {
    const savedVolume = localStorage.getItem("audioVolume");
    if (savedVolume) {
      volume.value = parseFloat(savedVolume);
      audio.volume = volume.value;
    }
  };

  const launchTrack = (src: string) => {
    getSavedVolume();
    setSrc(src);
    play();
  };

  const getSavedTrack = async () => {
    // Получаем текущий трек
    const savedTrack = localStorage.getItem("currentTrack");
    // Получаем текущие время
    const savedCurrentTime = localStorage.getItem("currentTime");

    // Если трека нет в локальном хранилище
    if (!savedTrack) return;

    // Если трек есть в локальном хранилище
    const track = JSON.parse(savedTrack);
    setCurrentTrack(track);

    // Получаем URL string file трека
    const fileTrack = await getFileTrack(track);

    if (!fileTrack) return;

    // Получаем громкость
    getSavedVolume();
    setSrc(fileTrack); // Запускаем трек

    // Получаем текущее время
    if (savedCurrentTime) {
      audio.currentTime = parseFloat(savedCurrentTime);
    }
  };

  const getFileTrack = async (track: Track) => {
    try {
      const blobTrack = await getFile(`${track.audioUrl}`); //blob file
      const fileTrack = URL.createObjectURL(blobTrack);

      return fileTrack;
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    }
  };

  // ▶️ Запуск трека
  const playTrack = async (track: Track) => {
    try {
      // Получаем URL string file трека
      const fileTrack = await getFileTrack(track);

      // Устанавливаем текущий трек
      localStorage.setItem("currentTrack", JSON.stringify(track));
      setCurrentTrack(track);

      if (fileTrack) {
        // Запускаем трек
        launchTrack(fileTrack);
      }
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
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
    currentTrack.value = null;
    currentTrackId.value = null;
    pause();
  };

  getSavedTrack();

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
