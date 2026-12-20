import { Modal } from '../../../../../shared/components/modal/Modal'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { ReservaForm } from './ReservaForm'

interface Props {
  reservaId?: string
  inicial?: { propiedadId?: string; fechaEntrada: string; fechaSalida: string }
  propiedades: Propiedad[]
  onGuardada: () => void
  onCerrar: () => void
}

/** La ficha de reserva dentro de una ventana. La usan el calendario y el listado. */
export function FichaReservaModal(props: Props) {
  return (
    <Modal onCerrar={props.onCerrar} ancho="max-w-3xl">
      <ReservaForm {...props} />
    </Modal>
  )
}
