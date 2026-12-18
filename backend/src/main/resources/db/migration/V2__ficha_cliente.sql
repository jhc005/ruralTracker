-- Ficha de cliente.
--   * Los datos de la persona pasan a la tabla huesped: se guardan una sola vez
--     y un mismo huésped puede tener varias reservas.
--   * La reserva guarda lo de esa estancia concreta.
--
-- Qué NO es una columna, porque se calcula:
--   * número de noches      = fecha_salida - fecha_entrada
--   * repite                = el huésped tiene más de una reserva
--   * reserva pagada        = suma de pagos >= importe_total
--   * fecha en que pagaron  = fecha del último pago
--   * resto por pagar       = importe_total - suma de pagos
--   * dinero que tienes en un mes = pagos cuya fecha cae en ese mes
--     (no la fecha de la estancia), menos los gastos de ese mes
--
-- En la ficha todo es opcional salvo la casa y las fechas, que salen
-- de pinchar en el calendario.

create table huesped (
    id         uuid        primary key default gen_random_uuid(),
    usuario_id uuid        not null references usuario (id) on delete cascade,
    nombre     text,
    dni        text,
    email      text,
    telefono   text,
    localidad  text,
    provincia  text,
    pais       text,
    creado_en  timestamptz not null default now(),
    unique (id, usuario_id)
);

create index idx_huesped_usuario on huesped (usuario_id);

-- Sin políticas: la Data API de Supabase no puede leer ni escribir nada
alter table huesped enable row level security;

-- La reserva guarda también el propietario, para que el huésped y la casa
-- tengan que ser del mismo usuario y para filtrar rápido por propietario.
alter table reserva add column usuario_id uuid;
update reserva r set usuario_id = p.usuario_id from propiedad p where p.id = r.propiedad_id;
alter table reserva alter column usuario_id set not null;
alter table reserva add foreign key (propiedad_id, usuario_id)
    references propiedad (id, usuario_id) on delete cascade;

-- Datos de la estancia
alter table reserva
    add column huesped_id         uuid,
    add column num_adultos        int           check (num_adultos >= 0),
    add column num_ninos          int           check (num_ninos >= 0),
    add column como_nos_conocio   text,                  -- Google, Instagram, boca a boca...
    add column recomendado        boolean       not null default false,
    add column precio_noche       numeric(10,2) check (precio_noche >= 0),
    add column suplemento         numeric(10,2) not null default 0 check (suplemento >= 0),
    add column fianza             numeric(10,2) check (fianza >= 0),   -- lo que se pide; lo cobrado va en pago
    add column fecha_mensaje_pago date;                  -- cuándo se le envió el mensaje para pagar

-- Las reservas que ya tuvieran datos de huésped: un huésped nuevo por reserva
update reserva set huesped_id = gen_random_uuid()
    where huesped_nombre is not null or huesped_email is not null or huesped_telefono is not null;
insert into huesped (id, usuario_id, nombre, email, telefono)
    select huesped_id, usuario_id, huesped_nombre, huesped_email, huesped_telefono
    from reserva where huesped_id is not null;
update reserva set num_adultos = num_huespedes where num_huespedes is not null;

alter table reserva
    drop column huesped_nombre,
    drop column huesped_email,
    drop column huesped_telefono,
    drop column num_huespedes;

-- El huésped tiene que ser del mismo propietario que la reserva
alter table reserva add foreign key (huesped_id, usuario_id)
    references huesped (id, usuario_id) on delete set null (huesped_id);

-- El portal ya no es obligatorio
alter table reserva alter column origen drop not null;

create index idx_reserva_usuario_fechas on reserva (usuario_id, fecha_entrada, fecha_salida);
create index idx_reserva_huesped        on reserva (huesped_id);
create index idx_pago_fecha             on pago (fecha);   -- para sumar los cobros de un mes
