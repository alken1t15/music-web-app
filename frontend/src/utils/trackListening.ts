import { isAxiosError } from "axios";
import { recordListening } from "../services/musicApi";

export const trackListening = (trackId: number, session: string) => {
  const eventId = crypto.randomUUID();
  let lastSample: { audioTime: number; wallTime: number } | undefined;
  let listened = 0;
  let attempts = 0;
  let nextRetry = 0;
  let pending = false;

  const resetSample = () => { lastSample = undefined; };

  const sample = (audio: HTMLAudioElement, currentSession: string | null) => {
    if (currentSession !== session || audio.seeking) {
      resetSample();
      return;
    }

    const now = performance.now();
    const previous = lastSample;
    const audioTime = audio.currentTime;
    lastSample = { audioTime, wallTime: now };
    if (!previous) return;

    const delta = audioTime - previous.audioTime;
    const elapsed = (now - previous.wallTime) / 1000;
    if (delta <= 0 || delta > elapsed * audio.playbackRate + 0.25) return;
    listened += Math.min(delta / audio.playbackRate, elapsed);

    const duration = Number.isFinite(audio.duration) && audio.duration > 0 ? audio.duration : 10;
    if (listened < Math.min(5, duration * 0.8) || pending || attempts >= 3 || now < nextRetry) return;
    pending = true;
    attempts++;
    void recordListening(trackId, eventId).then(() => {
      attempts = 3;
    }).catch(error => {
      const status = isAxiosError(error) ? error.response?.status : undefined;
      if (status && status < 500 && status !== 429) attempts = 3;
      nextRetry = performance.now() + 5000;
    }).finally(() => { pending = false; });
  };

  return { sample, resetSample, session };
};
