const VIDEO = /^https?:\/\/(?:(?:www\.|m\.)?youtube\.com\/(?:watch\?(?:\S*&)?v=|shorts\/|embed\/)|youtu\.be\/)([\w-]{11})(?:[?&#/]\S*)?$/;

export function youtubeId(url: string): string | null {
  return VIDEO.exec(url)?.[1] ?? null;
}

export function youtubeThumbnail(id: string): string {
  return `https://i.ytimg.com/vi/${id}/hqdefault.jpg`;
}

/** Prévia do card: muda (os navegadores só deixam tocar sozinho sem som), em loop e sem controles. */
export function youtubePreview(id: string): string {
  // O YouTube só repete um vídeo único quando ele também é informado como playlist.
  return `https://www.youtube-nocookie.com/embed/${id}?autoplay=1&mute=1&loop=1&playlist=${id}&controls=0&playsinline=1&rel=0`;
}

export function youtubePlayer(id: string): string {
  return `https://www.youtube-nocookie.com/embed/${id}?autoplay=1&playsinline=1&rel=0`;
}
