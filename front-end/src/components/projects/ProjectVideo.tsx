import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Play, X } from 'lucide-react';
import { youtubePlayer, youtubePreview } from './youtube';
import './project-video.css';

/** Prévia do vídeo sobre a capa do card. O clique abre o vídeo grande, com som. */
export function ProjectVideo({ videoId, title }: { videoId: string; title: string }) {
  const { t } = useTranslation();
  const buttonRef = useRef<HTMLButtonElement>(null);
  const dialogRef = useRef<HTMLDialogElement>(null);
  const [visible, setVisible] = useState(false);
  const [expanded, setExpanded] = useState(false);

  // Cada prévia é um player do YouTube: só existe enquanto o card está na tela.
  useEffect(() => {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    const observer = new IntersectionObserver((entries) => setVisible(entries.at(-1)!.isIntersecting));
    observer.observe(buttonRef.current!);
    return () => observer.disconnect();
  }, []);

  const expand = () => {
    setExpanded(true);
    dialogRef.current?.showModal();
  };
  const close = () => dialogRef.current?.close();

  return (
    <>
      {visible && !expanded && (
        <iframe
          className="project-video__preview"
          src={youtubePreview(videoId)}
          title={title}
          allow="autoplay"
          referrerPolicy="strict-origin-when-cross-origin"
          tabIndex={-1}
          aria-hidden="true"
        />
      )}
      <button
        ref={buttonRef}
        type="button"
        className="project-video__button"
        aria-label={t('projects.video.play', { title })}
        onClick={expand}
      >
        <Play size={20} aria-hidden="true" />
      </button>

      <dialog
        ref={dialogRef}
        className="project-video__dialog"
        aria-label={title}
        onClose={() => setExpanded(false)}
        onClick={(event) => {
          if (event.target === event.currentTarget) close();
        }}
      >
        {expanded && (
          <div className="project-video__player">
            <button
              type="button"
              className="project-video__close"
              aria-label={t('projects.video.close')}
              onClick={close}
            >
              <X size={20} aria-hidden="true" />
            </button>
            <iframe
              src={youtubePlayer(videoId)}
              title={title}
              allow="autoplay; encrypted-media; fullscreen; picture-in-picture"
              referrerPolicy="strict-origin-when-cross-origin"
              allowFullScreen
            />
          </div>
        )}
      </dialog>
    </>
  );
}
