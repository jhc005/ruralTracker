-- RuralTracker - modelo de datos inicial (PostgreSQL / Supabase)
-- Lo ejecuta Flyway automáticamente al arrancar Spring Boot.
--
-- Convenciones:
--   * Importes en euros, numeric(10,2).
--   * En una reserva, fecha_salida NO cuenta como noche ocupada
--     (entrada el 4 y salida el 7 = noches 4, 5 y 6), igual que en iCal.

-- Propietario. La contraseña vive en Supabase Auth.
create table usuario (
    id            uuid        primary key default gen_random_uuid(),
    auth_user_id  uuid        not null unique,           -- "sub" del JWT de Supabase
    email         text        not null,
    nombre        text,
    creado_en     timestamptz not null default now()
);

-- Casa en alquiler.
create table propiedad (
    id               uuid        primary key default gen_random_uuid(),
    usuario_id       uuid        not null references usuario (id) on delete cascade,
    nombre           text        not null,
    direccion        text,
    localidad        text,
    provincia        text,
    capacidad        int         not null check (capacidad > 0),
    registro_turismo text,
    activa           boolean     not null default true,
    creado_en        timestamptz not null default now(),
    unique (id, usuario_id)
);

-- Calendario iCal de una casa en una plataforma.
create table conexion_ical (
    id               uuid        primary key default gen_random_uuid(),
    propiedad_id     uuid        not null references propiedad (id) on delete cascade,
    plataforma       text        not null
                     check (plataforma in ('AIRBNB', 'BOOKING', 'TUSCASASRURALES', 'OTRA')),
    url              text        not null,
    activa           boolean     not null default true,
    ultima_sync      timestamptz,
    ultimo_error     text,
    creado_en        timestamptz not null default now(),
    unique (id, propiedad_id),
    unique (propiedad_id, url)
);

-- Reserva o bloqueo de fechas. conexion_id es null si se creó a mano.
-- No se prohíben solapes en BD: dos plataformas pueden traer la misma fecha
-- y queremos guardarlas para avisar del conflicto. El bloqueo de reservas
-- manuales solapadas lo hará el backend.
create table reserva (
    id               uuid          primary key default gen_random_uuid(),
    propiedad_id     uuid          not null references propiedad (id) on delete cascade,
    conexion_id      uuid,
    uid_externo      text,                               -- UID del evento iCal
    origen           text          not null
                     check (origen in ('DIRECTA', 'AIRBNB', 'BOOKING', 'TUSCASASRURALES', 'OTRA')),
    tipo             text          not null default 'RESERVA'
                     check (tipo in ('RESERVA', 'BLOQUEO')),
    estado           text          not null default 'CONFIRMADA'
                     check (estado in ('PENDIENTE', 'CONFIRMADA', 'CANCELADA')),
    fecha_entrada    date          not null,
    fecha_salida     date          not null,
    huesped_nombre   text,
    huesped_email    text,
    huesped_telefono text,
    num_huespedes    int           check (num_huespedes > 0),
    importe_total    numeric(10,2) check (importe_total >= 0),   -- null = sin rellenar
    comision         numeric(10,2) not null default 0 check (comision >= 0),
    notas            text,
    creado_en        timestamptz   not null default now(),
    check (fecha_salida > fecha_entrada),
    -- la conexión tiene que ser de la misma casa
    foreign key (conexion_id, propiedad_id)
        references conexion_ical (id, propiedad_id) on delete set null (conexion_id),
    unique (conexion_id, uid_externo)
);

-- Cobros de una reserva (señal, resto, fianza...). Lo pendiente se calcula.
create table pago (
    id         uuid          primary key default gen_random_uuid(),
    reserva_id uuid          not null references reserva (id) on delete cascade,
    concepto   text          not null
               check (concepto in ('SENAL', 'RESTO', 'FIANZA', 'DEVOLUCION', 'OTRO')),
    importe    numeric(10,2) not null check (importe > 0),
    fecha      date          not null,
    metodo     text          check (metodo in ('EFECTIVO', 'TRANSFERENCIA', 'TARJETA', 'BIZUM', 'PLATAFORMA')),
    creado_en  timestamptz   not null default now()
);

-- Plantilla de gasto que se repite (seguro, internet, hipoteca...).
create table gasto_recurrente (
    id           uuid          primary key default gen_random_uuid(),
    usuario_id   uuid          not null references usuario (id) on delete cascade,
    propiedad_id uuid,                                   -- null = gasto general
    categoria    text          not null
                 check (categoria in ('LUZ', 'AGUA', 'GAS', 'INTERNET', 'LIMPIEZA', 'REPARACIONES',
                                      'SEGURO', 'IMPUESTOS', 'HIPOTECA', 'SUMINISTROS', 'OTROS')),
    concepto     text          not null,
    importe      numeric(10,2) not null check (importe > 0),
    periodicidad text          not null
                 check (periodicidad in ('MENSUAL', 'TRIMESTRAL', 'SEMESTRAL', 'ANUAL')),
    fecha_inicio date          not null,
    fecha_fin    date          check (fecha_fin >= fecha_inicio),
    activo       boolean       not null default true,
    creado_en    timestamptz   not null default now(),
    unique (id, usuario_id),
    -- la casa tiene que ser del mismo usuario
    foreign key (propiedad_id, usuario_id)
        references propiedad (id, usuario_id) on delete cascade
);

-- Gasto real. Los recurrentes generan aquí una fila por periodo.
create table gasto (
    id            uuid          primary key default gen_random_uuid(),
    usuario_id    uuid          not null references usuario (id) on delete cascade,
    propiedad_id  uuid,                                  -- null = gasto general
    recurrente_id uuid,                                  -- null = gasto puntual
    categoria     text          not null
                  check (categoria in ('LUZ', 'AGUA', 'GAS', 'INTERNET', 'LIMPIEZA', 'REPARACIONES',
                                       'SEGURO', 'IMPUESTOS', 'HIPOTECA', 'SUMINISTROS', 'OTROS')),
    concepto      text          not null,
    importe       numeric(10,2) not null check (importe > 0),
    fecha         date          not null,
    archivo_path  text,                                  -- factura en Supabase Storage
    notas         text,
    creado_en     timestamptz   not null default now(),
    foreign key (propiedad_id, usuario_id)
        references propiedad (id, usuario_id) on delete cascade,
    foreign key (recurrente_id, usuario_id)
        references gasto_recurrente (id, usuario_id) on delete set null (recurrente_id),
    unique (recurrente_id, fecha)
);

create index idx_propiedad_usuario        on propiedad (usuario_id);
create index idx_reserva_propiedad_fechas on reserva (propiedad_id, fecha_entrada, fecha_salida);
create index idx_pago_reserva             on pago (reserva_id);
create index idx_gasto_usuario_fecha      on gasto (usuario_id, fecha);
create index idx_gasto_propiedad          on gasto (propiedad_id);
create index idx_gasto_rec_usuario        on gasto_recurrente (usuario_id);

-- RLS activado y sin políticas: la Data API de Supabase (clave pública) no
-- puede leer ni escribir nada. Todo el acceso pasa por Spring Boot.
alter table usuario          enable row level security;
alter table propiedad        enable row level security;
alter table conexion_ical    enable row level security;
alter table reserva          enable row level security;
alter table pago             enable row level security;
alter table gasto_recurrente enable row level security;
alter table gasto            enable row level security;
