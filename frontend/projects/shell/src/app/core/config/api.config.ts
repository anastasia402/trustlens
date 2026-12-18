const isDevelopment = window.location.port === '4200';

export const API_URL = isDevelopment
  ? 'http://localhost:8080/api'
  : `${window.location.origin}/api`;

const wsProtocol = window.location.protocol === 'https:'
  ? 'wss:'
  : 'ws:';

export const WS_URL = isDevelopment
  ? 'ws://localhost:8080/ws/notifications'
  : `${wsProtocol}//${window.location.host}/ws/notifications`;
