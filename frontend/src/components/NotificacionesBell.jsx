import { useState, useEffect, useCallback, useRef } from 'react';
import { useApi } from '../hooks/useApi';
import styles from './NotificacionesBell.module.css';

const POLL_MS = 15000;
const LS_KEY = 'mesatech_notif_last_read';

function toMensaje(item, esAdmin) {
  if (item.source === 'solicitud') {
    if (item.tipoEvento === 'CREADA')
      return esAdmin
        ? `Nueva solicitud #${item.solicitudId} registrada (prioridad nivel ${item.prioridadNivel})`
        : `Tu solicitud #${item.solicitudId} fue registrada`;
    if (item.tipoEvento === 'CAMBIO_PRIORIDAD')
      return esAdmin
        ? `Solicitud #${item.solicitudId}: prioridad cambió de ${item.estadoAnterior} a ${item.nuevoEstado}`
        : `Tu solicitud #${item.solicitudId}: prioridad cambió de ${item.estadoAnterior} a ${item.nuevoEstado}`;
    return esAdmin
      ? `Solicitud #${item.solicitudId}: estado cambió de ${item.estadoAnterior} a ${item.nuevoEstado}`
      : `Tu solicitud #${item.solicitudId} cambió de ${item.estadoAnterior} a ${item.nuevoEstado}`;
  }
  return `Prioridad renombrada de "${item.nombreAnterior}" a "${item.nombreNuevo}"`;
}

function formatRelativo(fecha) {
  if (!fecha) return '';
  const diff = Date.now() - new Date(fecha).getTime();
  const mins = Math.floor(diff / 60000);
  if (mins < 1) return 'ahora';
  if (mins < 60) return `hace ${mins}m`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `hace ${hrs}h`;
  return `hace ${Math.floor(hrs / 24)}d`;
}

export function NotificacionesBell({ role }) {
  const api = useApi();
  const esAdmin = role === 'ADMINISTRADOR';
  const [eventos, setEventos] = useState([]);
  const [open, setOpen] = useState(false);
  const [dropPos, setDropPos] = useState({ top: 0, left: 0 });
  const [lastRead, setLastRead] = useState(() => {
    try { return localStorage.getItem(LS_KEY) || ''; } catch { return ''; }
  });
  const ref = useRef(null);
  const btnRef = useRef(null);

  const fetchEventos = useCallback(async () => {
    try {
      if (esAdmin) {
        const [seguimiento, auditoria] = await Promise.allSettled([
          api.get('/v1/seguimiento/reciente'),
          api.get('/v1/catalogo/auditoria/reciente'),
        ]);
        const seg = seguimiento.status === 'fulfilled'
          ? (seguimiento.value || []).map(e => ({ ...e, source: 'solicitud' }))
          : [];
        const aud = auditoria.status === 'fulfilled'
          ? (auditoria.value || []).map(e => ({ ...e, source: 'prioridad' }))
          : [];
        const merged = [...seg, ...aud].sort(
          (a, b) => new Date(b.fechaProcesado) - new Date(a.fechaProcesado)
        );
        setEventos(merged.slice(0, 20));
      } else {
        const mis = await api.get('/v1/seguimiento/mis-eventos');
        setEventos((mis || []).map(e => ({ ...e, source: 'solicitud' })));
      }
    } catch {
      // silencioso
    }
  }, [api, esAdmin]);

  useEffect(() => {
    fetchEventos();
    const id = setInterval(fetchEventos, POLL_MS);
    return () => clearInterval(id);
  }, [fetchEventos]);

  // Cerrar al hacer click fuera
  useEffect(() => {
    const handler = (e) => { if (ref.current && !ref.current.contains(e.target)) setOpen(false); };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const noLeidos = eventos.filter(e => !lastRead || e.fechaProcesado > lastRead).length;

  const marcarLeidas = () => {
    const ahora = new Date().toISOString();
    try { localStorage.setItem(LS_KEY, ahora); } catch {}
    setLastRead(ahora);
  };

  const handleOpen = () => {
    if (!open && btnRef.current) {
      const r = btnRef.current.getBoundingClientRect();
      setDropPos({ top: r.bottom + 6, left: r.left });
    }
    setOpen(v => !v);
    if (!open) marcarLeidas();
  };

  return (
    <div className={styles.wrapper} ref={ref}>
      <button className={styles.bell} onClick={handleOpen} title="Notificaciones del sistema" ref={btnRef}>
        <IconBell />
        {noLeidos > 0 && (
          <span className={styles.badge}>{noLeidos > 9 ? '9+' : noLeidos}</span>
        )}
      </button>

      {open && (
        <div className={styles.dropdown} style={{ top: dropPos.top, left: dropPos.left }}>
          <div className={styles.header}>
            <span>Actividad reciente</span>
            {eventos.length > 0 && (
              <button className={styles.clearBtn} onClick={marcarLeidas}>
                Marcar leídas
              </button>
            )}
          </div>
          {eventos.length === 0 ? (
            <div className={styles.empty}>Sin actividad reciente</div>
          ) : (
            <ul className={styles.list}>
              {eventos.map((e, i) => {
                const esNuevo = !lastRead || e.fechaProcesado > lastRead;
                return (
                  <li key={i} className={`${styles.item} ${esNuevo ? styles.nuevo : ''}`}>
                    <span className={`${styles.dot} ${e.source === 'solicitud' ? styles.dotSol : styles.dotCat}`} />
                    <div className={styles.itemBody}>
                      <span className={styles.msg}>{toMensaje(e, esAdmin)}</span>
                      <span className={styles.time}>{formatRelativo(e.fechaProcesado)}</span>
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}

function IconBell() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
    </svg>
  );
}
