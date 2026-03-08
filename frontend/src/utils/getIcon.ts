import type { Component } from "vue";
import HomeIcon from "../components/icons/HomeIcon.vue";
import CollectionIcon from "../components/icons/CollectionIcon.vue";
import ExitIcon from "../components/icons/ExitIcon.vue";
import CrossIcon from "../components/icons/CrossIcon.vue";
import UploadIcon from "../components/icons/UploadIcon.vue";
import PictureIcon from "../components/icons/PictureIcon.vue";
import PlayIcon from "../components/icons/PlayIcon.vue";
import PencilIcon from "../components/icons/PencilIcon.vue";
import uploadTrackIcon from "../components/icons/uploadTrackIcon.vue";
import DotsIcon from "../components/icons/DotsIcon.vue";
import SearchIcon from "../components/icons/SearchIcon.vue";
import HeartIcon from "../components/icons/HeartIcon.vue";
import RepeatIcon from "../components/icons/RepeatIcon.vue";
import PreviousTrackIcon from "../components/icons/PreviousTrackIcon.vue";
import NextTrackIcon from "../components/icons/NextTrackIcon.vue";
import MuteIcon from "../components/icons/MuteIcon.vue";
import VolumeIcon from "../components/icons/VolumeIcon.vue";
import PauseIcon from "../components/icons/PauseIcon.vue";
import DeleteIcon from "../components/icons/DeleteIcon.vue";
import UserIcon from "../components/icons/UserIcon.vue";
import AboutIcon from "../components/icons/AboutIcon.vue";

const icons: Record<string, Component> = {
  home: HomeIcon,
  collection: CollectionIcon,
  exit: ExitIcon,
  cross: CrossIcon,
  upload: UploadIcon,
  picture: PictureIcon,
  play: PlayIcon,
  pencil: PencilIcon,
  uploadTrack: uploadTrackIcon,
  dots: DotsIcon,
  search: SearchIcon,
  heart: HeartIcon,
  repeat: RepeatIcon,
  prevTrack: PreviousTrackIcon,
  nextTrack: NextTrackIcon,
  mute: MuteIcon,
  volume: VolumeIcon,
  pause: PauseIcon,
  delete: DeleteIcon,
  user: UserIcon,
  about: AboutIcon,
};

const getIcon = (name: string): Component => {
  return icons[name];
};

export default getIcon;
