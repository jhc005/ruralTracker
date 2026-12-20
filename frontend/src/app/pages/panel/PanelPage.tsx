import { PanelReservas } from '../../modules/reserva/infrastructure/components/panel/PanelReservas'
import { UsuarioEstado } from '../../modules/usuario/infrastructure/components/UsuarioEstado'

export function PanelPage() {
  return (
    <>
      <h2 className="text-2xl font-semibold">Panel</h2>
      <UsuarioEstado />
      <PanelReservas />
    </>
  )
}
