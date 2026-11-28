import { NavLink } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { NotificacionesBell } from './NotificacionesBell';
import styles from './Sidebar.module.css';

const RABBITMQ_URL = import.meta.env.VITE_RABBITMQ_URL || 'http://35.170.123.150:15672';
const KAFKA_URL = import.meta.env.VITE_KAFKA_URL || 'http://100.62.122.241:8080';

const ROLE_CONFIG = {
  CLIENTE: {
    label: 'Cliente',
    cls: 'roleC',
    nav: [
      { to: '/mis-solicitudes', label: 'Mis Solicitudes', icon: IconList },
      { to: '/nueva-solicitud', label: 'Nueva Solicitud', icon: IconPlus },
    ],
  },
  OPERADOR: {
    label: 'Operador',
    cls: 'roleO',
    nav: [
      { to: '/solicitudes', label: 'Todas las Solicitudes', icon: IconList },
      { to: '/mis-solicitudes', label: 'Mis Asignadas', icon: IconAssign },
    ],
  },
  ADMINISTRADOR: {
    label: 'Administrador',
    cls: 'roleA',
    nav: [
      { to: '/solicitudes', label: 'Todas las Solicitudes', icon: IconList },
      { to: '/mis-solicitudes', label: 'Mis Solicitudes', icon: IconAssign },
      { to: '/catalogo', label: 'Catálogo', icon: IconGrid },
    ],
  },
};

export function Sidebar() {
  const { user, role, logout } = useAuth();
  if (!user) return null;

  const config = ROLE_CONFIG[role] || ROLE_CONFIG.CLIENTE;
  const initials = user.name
    .split(' ')
    .map((n) => n[0])
    .slice(0, 2)
    .join('')
    .toUpperCase();

  return (
    <aside className={styles.sidebar}>
      <div className={styles.brand}>
        <div className={styles.brandHeader}>
          <div className={styles.brandName}>
            Mesa<b>Tech</b>
          </div>
          {role === 'ADMINISTRADOR' && <NotificacionesBell />}
        </div>
        <span className={`${styles.roleBadge} ${styles[config.cls]}`}>
          {config.label}
        </span>
      </div>

      <nav className={styles.nav}>
        {config.nav.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `${styles.item}${isActive ? ' ' + styles.active : ''}`
            }
          >
            <Icon />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      {role === 'ADMINISTRADOR' && (
        <div className={styles.adminTools}>
          <div className={styles.toolsLabel}>Herramientas</div>
          <a
            href={RABBITMQ_URL}
            target="_blank"
            rel="noopener noreferrer"
            className={styles.toolLink}
            title="Consola de administración RabbitMQ"
          >
            <IconRabbit />
            <span>RabbitMQ</span>
            <IconExternal />
          </a>
          <a
            href={KAFKA_URL}
            target="_blank"
            rel="noopener noreferrer"
            className={styles.toolLink}
            title="Kafka UI — topics, consumers y lag"
          >
            <IconKafka />
            <span>Kafka UI</span>
            <IconExternal />
          </a>
        </div>
      )}

      <div className={styles.user}>
        <div className={styles.avatar}>{initials}</div>
        <div className={styles.userInfo}>
          <div className={styles.userName}>{user.name}</div>
          <div className={styles.userEmail}>{user.email}</div>
        </div>
        <button className={styles.logout} onClick={logout} title="Cerrar sesión">
          <IconLogout />
        </button>
      </div>
    </aside>
  );
}

function IconList() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <line x1="8" y1="6" x2="21" y2="6" /><line x1="8" y1="12" x2="21" y2="12" /><line x1="8" y1="18" x2="21" y2="18" />
      <circle cx="3" cy="6" r="1" fill="currentColor" /><circle cx="3" cy="12" r="1" fill="currentColor" /><circle cx="3" cy="18" r="1" fill="currentColor" />
    </svg>
  );
}

function IconPlus() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round">
      <circle cx="12" cy="12" r="10" /><line x1="12" y1="8" x2="12" y2="16" /><line x1="8" y1="12" x2="16" y2="12" />
    </svg>
  );
}

function IconAssign() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  );
}

function IconGrid() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round">
      <rect x="3" y="3" width="7" height="7" /><rect x="14" y="3" width="7" height="7" />
      <rect x="14" y="14" width="7" height="7" /><rect x="3" y="14" width="7" height="7" />
    </svg>
  );
}

function IconLogout() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9" />
    </svg>
  );
}

function IconRabbit() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="9" />
      <path d="M9 10c0-1.66 1.34-3 3-3s3 1.34 3 3v1H9v-1z" />
      <path d="M9 11v2a3 3 0 0 0 6 0v-2" />
      <line x1="12" y1="7" x2="12" y2="4" />
      <line x1="10" y1="5" x2="12" y2="4" />
      <line x1="14" y1="5" x2="12" y2="4" />
    </svg>
  );
}

function IconKafka() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="5" r="2" />
      <circle cx="5" cy="19" r="2" />
      <circle cx="19" cy="19" r="2" />
      <line x1="12" y1="7" x2="5" y2="17" />
      <line x1="12" y1="7" x2="19" y2="17" />
      <line x1="5" y1="17" x2="19" y2="17" />
    </svg>
  );
}

function IconExternal() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" style={{ width: 11, height: 11, opacity: 0.5, marginLeft: 'auto', flexShrink: 0 }}>
      <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6" />
      <polyline points="15 3 21 3 21 9" /><line x1="10" y1="14" x2="21" y2="3" />
    </svg>
  );
}
