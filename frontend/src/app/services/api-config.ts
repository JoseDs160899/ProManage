import { environment } from '../../environments/environment';

/** Base de la API REST (sin barra final). */
export const API_BASE_URL = environment.apiBaseUrl.replace(/\/$/, '');
