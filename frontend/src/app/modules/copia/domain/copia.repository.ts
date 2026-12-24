import type { ArchivoCopia, EstadoCopia } from './copia'

export interface ICopiaRepository {
  estado(): Promise<EstadoCopia>
  crear(): Promise<ArchivoCopia>
  restaurar(copia: Blob): Promise<void>
}
