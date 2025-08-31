import { defineStore } from "pinia";
import { ref, computed } from "vue";

import type { Track } from "../types/interfaces";

export const usePlayerStore = defineStore("audioplayer", () => {
  // Временные данные
  const playList = ref<Track[]>([
    {
      id: 1,
      title: "F1",
      url: "/music/1.mp3",
      poster:
        "https://s.yimg.com/ny/api/res/1.2/kIrvnjAkDkH9vQFaSpHUMw--/YXBwaWQ9aGlnaGxhbmRlcjt3PTEyMDA7aD02NzU-/https://media.zenfs.com/fr/allocine_all_news_896/b1426c07fbf0f31cfb0dc3844f656156",
      author: "Hans Zimmer",
    },
    {
      id: 2,
      title: "Bad romance",
      url: "/music/2.mp3",
      poster: "https://f4.bcbits.com/img/a0273398113_10.jpg",
      author: "Lady Gaga",
    },
    {
      id: 3,
      title: "Blank Space",
      url: "/music/3.mp3",
      poster:
        "https://avatars.yandex.net/get-music-content/192707/54d70bf4.a.3719536-2/m1000x1000?webp=falsehttps://avatars.yandex.net/get-music-content/192707/54d70bf4.a.3719536-2/m1000x1000?webp=false",
      author: "Taylor Swift",
    },
    {
      id: 4,
      title: "Kitty Theme",
      url: "/music/4.mp3",
      poster:
        "http://images-s.kinorium.com/movie/shot/2828885/w1500_52065302.jpg",
      author: "Cool author",
    },
    {
      id: 5,
      title: "Oppenheimer theme",
      url: "/music/5.mp3",
      poster:
        "https://cdnn21.img.ria.ru/images/07e6/0c/13/1839787512_332:0:3973:2048_1280x0_80_0_0_786994781aea4d302a363f1f1706080d.jpg",
      author: "Cool author",
    },
    {
      id: 6,
      title: "Silent hill 2 Promise",
      url: "/music/6.mp3",
      poster:
        "https://cdn.shazoo.ru/c1400x625/759740_HRLa7NO_silent-hill-2.jpg",
      author: "Someone",
    },
    {
      id: 7,
      title: "Родные люди",
      url: "/music/7.mp3",
      poster:
        "https://is1-ssl.mzstatic.com/image/thumb/Music2/v4/47/49/b0/4749b03c-2654-0f05-64ac-720bd463b18e/cover.jpg/1380x1380bb.webp",
      author: "Винтаж",
    },
    {
      id: 8,
      title: "Baby",
      url: "/music/8.mp3",
      poster:
        "https://www.shazam.com/mkimage/image/thumb/Music123/v4/7a/6c/9e/7a6c9eb5-4c6d-ff9d-9963-50f4c1ce913c/10UMGIM00481.rgb.jpg/1020x1020bb-60.webp",
      author: "Justin Bieber",
    },
    {
      id: 9,
      title: "Очень плохая девочка",
      url: "/music/9.mp3",
      poster:
        "https://cdn.lifehacker.ru/wp-content/uploads/2023/08/TRAVMA-SKIDRI-i-DVRKLXGHT_Ploxaya-devochka_1691001187.jpeg",
      author: "Винтаж",
    },
  ]);

  // Новый экземпляр
  const audio = new Audio();

  // Playtrack
  const wasPlayingBefore = ref(false);
  const isPlaying = ref(false);
  const currentTrackIndex = ref<number | null>(null);
  const isSeeking = ref(false);

  const currentTrack = computed(() => {
    if (
      currentTrackIndex.value == null ||
      currentTrackIndex.value < 0 ||
      currentTrackIndex.value >= playList.value.length
    ) {
      return null;
    }

    return playList.value[currentTrackIndex.value];
  });

  // volume
  const volume = ref(0.1);
  const previousVolume = ref<number | null>(null);
  const isMuted = ref(false);

  // progress bar
  const currentTime = ref(0);
  const duration = ref(0);

  // looping
  const isLooping = ref(false);

  // update текущего времени
  audio.addEventListener("timeupdate", () => {
    currentTime.value = audio.currentTime;
  });

  // определение длительности трека
  audio.addEventListener("loadedmetadata", () => {
    duration.value = audio.duration;
  });

  // Базовые методы audio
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

  // Методы PlayerBar
  const playTrack = (index: number) => {
    currentTrackIndex.value = index;

    const track = currentTrack.value;
    if (track) {
      setSrc(track.url);
    }
    audio.volume = volume.value;
    play();
  };

  const prevTrack = () => {
    if (currentTrackIndex.value == null || playList.value.length === 0) return;

    const prevIndex =
      (currentTrackIndex.value - 1 + playList.value.length) %
      playList.value.length;

    currentTime.value = 0;
    playTrack(prevIndex);
  };

  const nextTrack = () => {
    if (currentTrackIndex.value == null || playList.value.length === 0) return;

    const nextIndex = (currentTrackIndex.value + 1) % playList.value.length;
    console.log(nextIndex);

    currentTime.value = 0;
    playTrack(nextIndex);
  };

  const togglePlayPause = () => {
    isPlaying.value ? pause() : play();
    console.log(isPlaying.value);
  };

  onEnded(() => {
    nextTrack();
  });

  const setVolume = (value: number) => {
    volume.value = value;
    audio.volume = value;

    if (volume.value === 0) isMuted.value = true;
  };

  const toggleMuted = () => {
    isMuted.value = !isMuted.value;

    if (previousVolume.value !== null && !isMuted.value) {
      setVolume(previousVolume.value);
      console.log(volume.value);
    } else {
      previousVolume.value = volume.value;
      setVolume(0);
    }
  };

  const toggleLooping = () => {
    isLooping.value = !isLooping.value;
    audio.loop = isLooping.value;
  };

  return {
    playList,
    currentTrackIndex,
    currentTrack,
    isPlaying,
    volume,
    audio,
    currentTime,
    duration,
    isLooping,
    isSeeking,
    wasPlayingBefore,
    isMuted,

    play,
    pause,
    playTrack,
    prevTrack,
    nextTrack,
    togglePlayPause,
    setVolume,
    toggleMuted,
    toggleLooping,
  };
});
