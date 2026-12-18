-- Asistente de IA: guarda los correos que mandan los portales y lo que la IA
-- propone rellenar a partir de ellos.
--
-- Flujo: llega un mensaje (PENDIENTE) -> la IA lo lee y deja su propuesta en
-- datos_extraidos (ANALIZADO) -> el propietario la revisa y la aplica a la
-- reserva (APLICADO) o la descarta (DESCARTADO).
--
-- La IA nunca escribe directamente en la reserva: el cuerpo de un correo es
-- texto que escribe un tercero y no se puede dar por bueno sin revisarlo.

-- Cómo se llama la casa en cada portal ("Los Cerezos", "Los Cerezos Dos"...),
-- para que la IA sepa a qué casa se refiere un correo.
alter table conexion_ical add column nombre_anuncio text;

-- Hace falta para que el mensaje solo pueda enlazar reservas del mismo propietario
alter table reserva add unique (id, usuario_id);

create table mensaje_portal (
    id              uuid        primary key default gen_random_uuid(),
    usuario_id      uuid        not null references usuario (id) on delete cascade,
    propiedad_id    uuid,                                  -- casa a la que se refiere, si se sabe
    reserva_id      uuid,                                  -- reserva a la que afecta, si se sabe
    portal          text        check (portal in ('AIRBNB', 'BOOKING', 'TUSCASASRURALES', 'OTRA')),
    ingesta         text        not null default 'PEGADO'
                    check (ingesta in ('PEGADO', 'REENVIO', 'GMAIL')),
    id_externo      text,                                  -- Message-ID del correo, para no duplicarlo
    remitente       text,
    asunto          text,
    cuerpo          text        not null,
    recibido_en     timestamptz,
    tipo            text        check (tipo in ('NUEVA_RESERVA', 'MODIFICACION', 'CANCELACION',
                                                'MENSAJE_HUESPED', 'PAGO', 'RESENA', 'OTRO')),
    estado          text        not null default 'PENDIENTE'
                    check (estado in ('PENDIENTE', 'ANALIZADO', 'APLICADO', 'DESCARTADO', 'ERROR')),
    datos_extraidos jsonb,                                 -- propuesta de la IA, campo a campo
    modelo          text,                                  -- qué modelo lo analizó
    error           text,
    analizado_en    timestamptz,
    aplicado_en     timestamptz,
    creado_en       timestamptz not null default now(),
    -- casa y reserva tienen que ser del mismo propietario; si se borran, el mensaje se conserva
    foreign key (propiedad_id, usuario_id)
        references propiedad (id, usuario_id) on delete set null (propiedad_id),
    foreign key (reserva_id, usuario_id)
        references reserva (id, usuario_id) on delete set null (reserva_id),
    unique (usuario_id, id_externo)
);

create index idx_mensaje_usuario_estado on mensaje_portal (usuario_id, estado, creado_en desc);
create index idx_mensaje_reserva        on mensaje_portal (reserva_id);

-- Sin políticas: la Data API de Supabase no puede leer ni escribir nada
alter table mensaje_portal enable row level security;
