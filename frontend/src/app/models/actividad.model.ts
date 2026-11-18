export interface Actividad {
  id?: number;
  tipo: string;
  detalle: string;
  usuario: string;
  creadoEn?: string;
  proyectoId?: number | null;
}
